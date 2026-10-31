package com.gorent.gorent.model;

import java.math.BigDecimal;

/**
 * The kind of return a renter asks for when giving a vehicle back. The type
 * determines which extra terms apply and how the final cost is calculated, so
 * it is fixed when the {@link ReturnRequest} is created and does not change.
 *
 * <p>Reference: SRS §3.1.5.3 (returning).</p>
 */
public enum ReturnType {

    /**
     * The rent period finished and the vehicle is returned as agreed. No extra
     * charge beyond the originally agreed cost; owner and renter simply confirm.
     */
    ON_TIME,

    /**
     * The renter returns the vehicle before the agreed end date. An early-return
     * fee may apply. The amount owed is pro-rated for the time actually used:
     * <pre>cost = (agreedCost / agreedDuration) * daysUsed + earlyReturnFee</pre>
     */
    EARLY,

    /**
     * The renter keeps the vehicle longer than agreed. The owner sets an extra
     * cost and an extra duration; the rental is extended rather than ended:
     * <pre>
     *   totalCost       = agreedCost + extraCost
     *   expectedReturn  = originalDuration + extendDuration
     * </pre>
     * Here {@code extraCost} and {@code extendDuration} cover only the added
     * days — not the whole rental. See {@link BigDecimal} fields on
     * {@link ReturnRequest}.
     */
    EXTENSION
}
