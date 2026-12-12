package com.gorent.gorent.services;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.gorent.gorent.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Finishes account deletions. When a user asks to delete the account it is locked
 * (DELETION_PENDING) for a few minutes; after that this job removes the user together
 * with their vehicles, photos, rent requests, rentals, reviews, notifications and codes.
 * Audit-log rows are kept, only their link to the user is cleared.
 */
@Service
public class AccountPurgeService {
    @org.springframework.beans.factory.annotation.Autowired
    private AvatarService avatarService;

    private static final Logger log = LoggerFactory.getLogger(AccountPurgeService.class);

    @PersistenceContext
    private EntityManager em;

    private final VehicleService vehicleService;
    private final VehicleImageService imageService;
    private final NotificationService notifications;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    public AccountPurgeService(VehicleService vehicleService, VehicleImageService imageService,
            NotificationService notifications, JdbcTemplate jdbc, PlatformTransactionManager txManager) {
        this.vehicleService = vehicleService;
        this.imageService = imageService;
        this.notifications = notifications;
        this.jdbc = jdbc;
        this.tx = new TransactionTemplate(txManager);
    }

    @Scheduled(fixedDelay = 30 * 1000, initialDelay = 15 * 1000)
    public void purgeDue() {
        List<Long> due;
        try {
            due = tx.execute(s -> em.createQuery(
                    "select u.id from User u where u.accountStatus = :st and u.lockedUntil is not null and u.lockedUntil < :now",
                    Long.class)
                    .setParameter("st", User.AccountStatus.DELETION_PENDING)
                    .setParameter("now", LocalDateTime.now()).getResultList());
        } catch (RuntimeException e) {
            log.warn("Account deletion check failed: {}", e.toString());
            return;
        }
        if (due == null) return;
        for (Long id : due) {
            try {
                tx.executeWithoutResult(s -> purge(id));
                try { // sign the deleted user out everywhere
                    jdbc.update("DELETE FROM SPRING_SESSION WHERE PRINCIPAL_NAME = ?", String.valueOf(id));
                } catch (RuntimeException ignored) { /* no session table in this profile */ }
                log.info("Deleted account {} and everything that belonged to it", id);
            } catch (RuntimeException e) {
                log.error("Could not delete account {}: {}", id, e.toString());
            }
        }
    }

    /** Runs inside a transaction. */
    private void purge(Long userId) {
        // 1. the user's vehicles (photos, rent requests, rentals, reviews of those vehicles)
        List<Long> vehicleIds = em.createQuery("select v.id from Vehicle v where v.owner.id = :u", Long.class)
                .setParameter("u", userId).getResultList();
        for (Long vid : vehicleIds) {
            List<Long> waiting = em.createQuery(
                    "select r.renter.id from RentRequest r where r.vehicle.id = :v and r.requestStatus in "
                            + "(com.gorent.gorent.entity.RentRequest$RequestStatus.PENDING, com.gorent.gorent.entity.RentRequest$RequestStatus.NEGOTIATING)",
                    Long.class).setParameter("v", vid).getResultList();
            for (Long renterId : waiting)
                notifications.notify(renterId, "A vehicle you asked to rent is no longer available because its owner deleted their account.", "/browse");
            imageService.deleteFiles(vid);
            vehicleService.deleteVehicle(vid);
        }
        // 2. what the user rented from other people
        String mine = "(select r.requestId from RentRequest r where r.renter.id = :u)";
        em.createQuery("delete from ReturnRequest x where x.request.requestId in " + mine).setParameter("u", userId).executeUpdate();
        em.createQuery("delete from RentalTerms x where x.request.requestId in " + mine).setParameter("u", userId).executeUpdate();
        em.createQuery("delete from VehicleReview x where x.request.requestId in " + mine).setParameter("u", userId).executeUpdate();
        em.createQuery("delete from RentRequest r where r.renter.id = :u").setParameter("u", userId).executeUpdate();
        // 3. small things that point at the user
        em.createQuery("delete from VehicleComment r where r.parentId in (select c.id from VehicleComment c where c.authorId = :u)").setParameter("u", userId).executeUpdate();
        em.createQuery("delete from VehicleComment c where c.authorId = :u").setParameter("u", userId).executeUpdate();
        avatarService.delete(userId);
        em.createQuery("delete from Notification n where n.userId = :u").setParameter("u", userId).executeUpdate();
        em.createQuery("delete from Otp o where o.user.id = :u").setParameter("u", userId).executeUpdate();
        em.createQuery("delete from ModerationAction m where m.moderator.id = :u").setParameter("u", userId).executeUpdate();
        em.createQuery("update AuditLog a set a.actor = null where a.actor.id = :u").setParameter("u", userId).executeUpdate();
        em.flush();
        em.clear();
        // 4. the user
        em.createQuery("delete from User u where u.id = :u").setParameter("u", userId).executeUpdate();
    }
}
