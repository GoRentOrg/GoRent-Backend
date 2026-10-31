package com.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A request to return a rented vehicle (SRS 3.1.5.3). Each return request has a
 * type (on time, early, extension) with slightly different terms.
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors.</p>
 */
public class ReturnRequest {

    private Long id;

    private Long rentalId;
    private Long vehicleId;
    private Long renterId;
    private Long ownerId;

    private ReturnType type;
    private ReturnRequestStatus status = ReturnRequestStatus.PENDING;

    // --- Early return (SRS 3.1.5.3): cost = (cost/duration)*spent + fee -----
    private BigDecimal earlyReturnFee;

    // --- Extension (SRS 3.1.5.3): extra cost + extra duration ---------------
    private BigDecimal extraCost;
    private Integer extendDurationDays;

    private String pickupLocation;

    private Instant createdAt;
    private Instant expiresAt;

    private boolean renterConfirmed;
    private boolean ownerConfirmed;

    // TODO: JPA annotations, accessors.
}
