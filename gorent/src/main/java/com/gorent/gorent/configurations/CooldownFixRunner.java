package com.gorent.gorent.configurations;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.gorent.gorent.entity.RentRequest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * One-off clean-up: requests declined while the wait was still 24 hours keep a far-away
 * "ask again" time. Shorten those to the new 10 minute rule. Does nothing once they are fixed.
 */
@Component
public class CooldownFixRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(CooldownFixRunner.class);
    private static final int OLD_EXTRA_HOURS = 14; // 24 h old rule minus 10 min new rule

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;

    public CooldownFixRunner(TransactionTemplate tx) { this.tx = tx; }

    @Override
    public void run(ApplicationArguments args) {
        try {
            tx.executeWithoutResult(s -> {
                LocalDateTime limit = LocalDateTime.now().plusMinutes(10);
                List<RentRequest> rows = em.createQuery(
                        "select r from RentRequest r where r.requestStatus = :st and r.expiresAt > :limit", RentRequest.class)
                        .setParameter("st", RentRequest.RequestStatus.DECLINED)
                        .setParameter("limit", limit).getResultList();
                for (RentRequest r : rows) {
                    LocalDateTime shorter = r.getExpiresAt().minusHours(OLD_EXTRA_HOURS);
                    r.setExpiresAt(shorter.isAfter(limit) ? limit : shorter);
                }
                if (!rows.isEmpty()) log.info("Shortened the wait after a decline on {} old request(s)", rows.size());
            });
        } catch (RuntimeException e) {
            log.warn("Cooldown clean-up skipped: {}", e.getMessage());
        }
    }
}
