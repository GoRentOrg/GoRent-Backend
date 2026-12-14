package com.gorent.gorent.configurations;

import com.gorent.gorent.entity.VehicleCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

/** Makes sure every vehicle category exists, so an already running database gets new ones without a reset. Safe to run on every start. */
@Component
@Order(49)
public class EnsureCategories implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(EnsureCategories.class);

    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("Car", "Passenger cars for travel and daily transportation.");
        CATEGORIES.put("Truck", "Utility vehicles for hauling and transport.");
        CATEGORIES.put("Motorbike", "Motorbikes for personal transport.");
        CATEGORIES.put("Bus", "Buses and minibuses for groups and long trips.");
        CATEGORIES.put("Bicycle", "Bicycles for short trips and leisure.");
        CATEGORIES.put("E-scooter", "Electric scooters for short city trips.");
        CATEGORIES.put("Other", "Other motorised or pedal vehicles. Describe it and any licence it needs.");
    }

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;

    public EnsureCategories(PlatformTransactionManager txManager) {
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer added = tx.execute(s -> {
                int n = 0;
                for (Map.Entry<String, String> e : CATEGORIES.entrySet()) {
                    Long found = em.createQuery("select count(c) from VehicleCategory c where lower(c.name) = :n", Long.class)
                            .setParameter("n", e.getKey().toLowerCase()).getSingleResult();
                    if (found == 0) {
                        VehicleCategory c = new VehicleCategory();
                        c.setName(e.getKey());
                        c.setDescription(e.getValue());
                        em.persist(c);
                        n++;
                    }
                }
                return n;
            });
            if (added != null && added > 0) log.info("Added {} missing vehicle categories", added);
        } catch (RuntimeException ex) {
            log.warn("Could not add vehicle categories: {}", ex.toString());
        }
    }
}
