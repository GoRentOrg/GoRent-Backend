package com.gorent.gorent.configurations;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentalTerms;
import com.gorent.gorent.entity.ReturnRequest;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Early returns are charged only for the days used. Rentals that were completed before that rule existed
 * still carry the full cost, so lower them once. Idempotent: the cost is only ever capped at
 * (daily price x days used), never raised or lowered a second time.
 */
@Component
@Order(40)
public class EarlyReturnCostFix implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(EarlyReturnCostFix.class);

    @PersistenceContext
    private EntityManager em;
    private final TransactionTemplate tx;

    public EarlyReturnCostFix(PlatformTransactionManager txManager) {
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer n = tx.execute(s -> {
                List<Object[]> rows = em.createQuery(
                        "select t, rr from RentalTerms t, ReturnRequest rr where rr.request = t.request "
                                + "and rr.requestType = com.gorent.gorent.entity.ReturnRequest$ReturnRequestType.EARLY "
                                + "and rr.requestStatus = com.gorent.gorent.entity.ReturnRequest$ReturnRequestStatus.RETURNED "
                                + "and t.request.rentalStatus = com.gorent.gorent.entity.RentRequest$RentalStatus.COMPLETED",
                        Object[].class).getResultList();
                int changed = 0;
                for (Object[] r : rows) {
                    RentalTerms t = (RentalTerms) r[0];
                    ReturnRequest rr = (ReturnRequest) r[1];
                    BigDecimal daily = t.getRequest().getVehicle().getBaseDailyPrice();
                    if (daily == null || t.getStartDate() == null || rr.getProposedReturnDate() == null) continue;
                    long used = Math.max(1, ChronoUnit.DAYS.between(t.getStartDate(), rr.getProposedReturnDate()) + 1);
                    BigDecimal cap = daily.multiply(BigDecimal.valueOf(used)).setScale(2, java.math.RoundingMode.HALF_UP);
                    if (t.getAgreedCost().compareTo(cap) > 0) {
                        t.setAgreedCost(cap);
                        changed++;
                    }
                }
                return changed;
            });
            if (n != null && n > 0) log.info("Early returns now charged for days used: updated {} rentals", n);
        } catch (RuntimeException e) {
            log.warn("Could not update early-return costs: {}", e.toString());
        }
    }
}
