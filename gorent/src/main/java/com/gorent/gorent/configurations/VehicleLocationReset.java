package com.gorent.gorent.configurations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * A vehicle is shown in its owner's city. Older vehicles may still carry a location of their own
 * (from the time it was chosen per vehicle), so clear it once on start. Safe to run every time.
 */
@Component
@Order(30)
public class VehicleLocationReset implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(VehicleLocationReset.class);

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;

    public VehicleLocationReset(PlatformTransactionManager txManager) {
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer n = tx.execute(s -> em.createQuery(
                    "update Vehicle v set v.street = null, v.landmark = null where v.street is not null or v.landmark is not null")
                    .executeUpdate());
            if (n != null && n > 0) log.info("Vehicles now use their owner's city: reset {} vehicle locations", n);
        } catch (RuntimeException e) {
            log.warn("Could not reset vehicle locations: {}", e.toString());
        }
    }
}
