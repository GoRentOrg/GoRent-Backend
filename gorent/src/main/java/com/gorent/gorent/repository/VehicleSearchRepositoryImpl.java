package com.gorent.gorent.repository;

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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleCategory;
import com.gorent.gorent.entity.VehicleImage;
import com.gorent.gorent.entity.VehicleSummary;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VehicleSearchRepositoryImpl implements VehicleSearchRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<VehicleSummary> search(VehicleSearchCondition c, Pageable pageable) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        // ---------- Data query ----------
        CriteriaQuery<VehicleSummary> q = cb.createQuery(VehicleSummary.class);
        Root<Vehicle> v = q.from(Vehicle.class);
        Join<Vehicle, User> owner = v.join("owner");
        Join<Vehicle, VehicleCategory> category = v.join("category");

        // Subquery: MIN(i.imagePath) of the vehicle's thumbnail images
        Subquery<String> thumb = q.subquery(String.class);
        Root<VehicleImage> i = thumb.from(VehicleImage.class);
        thumb.select(cb.least(i.<String>get("imagePath")))
                .where(
                        cb.equal(i.get("vehicle").get("id"), v.get("id")),
                        cb.isTrue(i.<Boolean>get("thumbnail")));

        q.select(cb.construct(VehicleSummary.class,
                v.get("id"),
                owner.get("username"),
                v.get("model"),
                v.get("make"),
                category.get("name"),
                v.get("baseDailyPrice"),
                thumb));

        q.where(predicates(cb, v, owner, category, c).toArray(Predicate[]::new));

        // Sorting: allowed names are the keys of this map
        Map<String, Expression<?>> sortable = Map.of(
                "id", v.get("id"),
                "username", owner.get("username"),
                "model", v.get("model"),
                "make", v.get("make"),
                "categoryName", category.get("name"),
                "baseDailyPrice", v.get("baseDailyPrice"));

        List<Order> orders = new ArrayList<>();
        for (Sort.Order o : pageable.getSort()) {
            Expression<?> expr = sortable.get(o.getProperty());
            if (expr == null)
                continue; // ignore unknown fields
            orders.add(o.isAscending() ? cb.asc(expr) : cb.desc(expr));
        }
        orders.add(cb.asc(v.get("id"))); // stable tie-breaker
        q.orderBy(orders);

        List<VehicleSummary> content = em.createQuery(q)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        // ---------- Count query (same filters) ----------
        CriteriaQuery<Long> countQ = cb.createQuery(Long.class);
        Root<Vehicle> cv = countQ.from(Vehicle.class);
        Join<Vehicle, User> cOwner = cv.join("owner");
        Join<Vehicle, VehicleCategory> cCategory = cv.join("category");

        countQ.select(cb.count(cv));
        countQ.where(predicates(cb, cv, cOwner, cCategory, c).toArray(Predicate[]::new));

        long total = em.createQuery(countQ).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    // One place for all filters, used by both queries
    private List<Predicate> predicates(CriteriaBuilder cb,
            Root<Vehicle> v,
            Join<Vehicle, User> owner,
            Join<Vehicle, VehicleCategory> category,
            VehicleSearchCondition c) {
        List<Predicate> p = new ArrayList<>();

        cb.equal(v.get("vehicleStatus"), Vehicle.VehicleStatus.RENTABLE);

        if (hasText(c.getOwner()))
            p.add(cb.equal(owner.get("username"), c.getOwner()));

        if (c.getCategory() != null)
            p.add(cb.equal(category.get("id"), c.getCategory()));

        if (hasText(c.getBrand()))
            p.add(cb.equal(v.get("make"), c.getBrand()));

        if (hasText(c.getModel()))
            p.add(cb.like(v.get("model"), c.getModel() + "%"));

        if (c.getMinBaseDailyPrice() != null)
            p.add(cb.greaterThanOrEqualTo(v.<BigDecimal>get("baseDailyPrice"), c.getMinBaseDailyPrice()));

        if (c.getMaxBaseDailyPrice() != null)
            p.add(cb.lessThanOrEqualTo(v.<BigDecimal>get("baseDailyPrice"), c.getMaxBaseDailyPrice()));

        return p;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}