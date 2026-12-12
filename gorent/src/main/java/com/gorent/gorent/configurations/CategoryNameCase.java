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

/** Category names such as CAR / MOTORBIKE are shown as Car / Motorbike. Safe to run on every start. */
@Component
@Order(50)
public class CategoryNameCase implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(CategoryNameCase.class);

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;

    public CategoryNameCase(PlatformTransactionManager txManager) {
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer n = tx.execute(s -> {
                int changed = 0;
                for (VehicleCategory c : em.createQuery("select c from VehicleCategory c", VehicleCategory.class).getResultList()) {
                    String name = c.getName();
                    if (name != null && name.length() > 1 && name.equals(name.toUpperCase()) && !name.equals(name.toLowerCase())) {
                        c.setName(name.substring(0, 1) + name.substring(1).toLowerCase());
                        changed++;
                    }
                }
                return changed;
            });
            if (n != null && n > 0) log.info("Category names now use normal capitalisation ({} changed)", n);
        } catch (RuntimeException e) {
            log.warn("Could not update category names: {}", e.toString());
        }
    }
}
