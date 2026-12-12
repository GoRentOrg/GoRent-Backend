package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleCategory;
import com.gorent.gorent.entity.VehicleImage;
import com.gorent.gorent.entity.VehicleSummary;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/** The one search used by the Browse page: text, category, city, price range and sorting. */
@Service
public class VehicleFinder {
    public static final int PAGE_SIZE = 12;

    @PersistenceContext
    private EntityManager em;

    public record Filter(String q, Long category, Long region, Long city, BigDecimal minPrice, BigDecimal maxPrice, String sort) {}

    @Transactional(readOnly = true)
    public Page<VehicleSummary> find(Filter f, int page) {
        int pageNo = Math.max(1, page);
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaQuery<VehicleSummary> q = cb.createQuery(VehicleSummary.class);
        Root<Vehicle> v = q.from(Vehicle.class);
        Join<Vehicle, User> owner = v.join("owner");
        Join<Vehicle, VehicleCategory> category = v.join("category");

        Subquery<String> thumb = q.subquery(String.class);
        Root<VehicleImage> i = thumb.from(VehicleImage.class);
        thumb.select(cb.least(i.<String>get("imagePath")))
                .where(cb.equal(i.get("vehicle").get("id"), v.get("id")), cb.isTrue(i.<Boolean>get("thumbnail")));

        var shownCity = owner.join("street", jakarta.persistence.criteria.JoinType.LEFT)
                .join("city", jakarta.persistence.criteria.JoinType.LEFT);
        q.select(cb.construct(VehicleSummary.class, v.get("id"), owner.get("username"), v.get("model"),
                v.get("make"), category.get("name"), v.get("baseDailyPrice"), thumb, shownCity.<String>get("name"), owner.<String>get("nickname")));
        q.where(predicates(cb, v, owner, category, f).toArray(Predicate[]::new));

        List<Order> orders = new ArrayList<>();
        String sort = f.sort() == null ? "newest" : f.sort();
        switch (sort) {
            case "price_asc" -> orders.add(cb.asc(v.get("baseDailyPrice")));
            case "price_desc" -> orders.add(cb.desc(v.get("baseDailyPrice")));
            case "name" -> { orders.add(cb.asc(cb.lower(v.<String>get("make")))); orders.add(cb.asc(cb.lower(v.<String>get("model")))); }
            default -> { }
        }
        orders.add(cb.desc(v.get("id"))); // newest first / stable tie-breaker
        q.orderBy(orders);

        List<VehicleSummary> content = em.createQuery(q)
                .setFirstResult((pageNo - 1) * PAGE_SIZE).setMaxResults(PAGE_SIZE).getResultList();

        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Vehicle> cv = cq.from(Vehicle.class);
        Join<Vehicle, User> co = cv.join("owner");
        Join<Vehicle, VehicleCategory> cc = cv.join("category");
        cq.select(cb.count(cv)).where(predicates(cb, cv, co, cc, f).toArray(Predicate[]::new));
        long total = em.createQuery(cq).getSingleResult();

        return new PageImpl<>(content, PageRequest.of(pageNo - 1, PAGE_SIZE), total);
    }

    private List<Predicate> predicates(CriteriaBuilder cb, Root<Vehicle> v, Join<Vehicle, User> owner,
            Join<Vehicle, VehicleCategory> category, Filter f) {
        List<Predicate> p = new ArrayList<>();
        p.add(cb.equal(v.get("vehicleStatus"), Vehicle.VehicleStatus.RENTABLE));
        p.add(cb.notEqual(owner.get("accountStatus"), User.AccountStatus.DELETION_PENDING));

        if (f.q() != null && !f.q().isBlank()) {
            for (String token : f.q().trim().toLowerCase().split("\\s+")) {
                String like = "%" + token.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                p.add(cb.or(
                        cb.like(cb.lower(v.<String>get("make")), like, '\\'),
                        cb.like(cb.lower(v.<String>get("model")), like, '\\'),
                        cb.like(cb.lower(owner.<String>get("username")), like, '\\'),
                        cb.like(cb.lower(cb.coalesce(owner.<String>get("nickname"), "")), like, '\\'),
                        cb.like(cb.lower(category.<String>get("name")), like, '\\')));
            }
        }
        if (f.category() != null) p.add(cb.equal(category.get("id"), f.category()));
        // the vehicle's own city, or its owner's when the vehicle has none
        var vCity = v.join("street", jakarta.persistence.criteria.JoinType.LEFT).join("city", jakarta.persistence.criteria.JoinType.LEFT);
        var oCity = owner.join("street", jakarta.persistence.criteria.JoinType.LEFT).join("city", jakarta.persistence.criteria.JoinType.LEFT);
        if (f.region() != null) p.add(cb.equal(cb.coalesce(
                vCity.join("region", jakarta.persistence.criteria.JoinType.LEFT).get("id"),
                oCity.join("region", jakarta.persistence.criteria.JoinType.LEFT).get("id")), f.region()));
        if (f.city() != null) p.add(cb.equal(cb.coalesce(vCity.get("id"), oCity.get("id")), f.city()));
        if (f.minPrice() != null) p.add(cb.greaterThanOrEqualTo(v.<BigDecimal>get("baseDailyPrice"), f.minPrice()));
        if (f.maxPrice() != null) p.add(cb.lessThanOrEqualTo(v.<BigDecimal>get("baseDailyPrice"), f.maxPrice()));
        return p;
    }
}
