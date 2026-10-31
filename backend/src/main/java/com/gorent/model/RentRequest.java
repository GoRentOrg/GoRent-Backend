package com.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A request from a renter to rent a vehicle, negotiated with the owner
 * (SRS 3.1.5.1). Has a one-week lifespan.
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors.</p>
 */
public class RentRequest {

    private Long id;

    private Long vehicleId;
    private Long renterId;
    private Long ownerId;

    private RentRequestStatus status = RentRequestStatus.PENDING;

    // --- Agreed terms (SRS 3.1.5.1) ----------------------------------------
    private BigDecimal cost;
    private Integer durationDays;
    private String maintenanceTerms;
    private String pickupLocation;

    // --- Lifespan tracking (one week, SRS 3.1.5.1) -------------------------
    private Instant createdAt;
    private Instant expiresAt;

    // Terms must be re-accepted if changed (SRS 3.1.5.1 step 7).
    private boolean renterAccepted;
    private boolean ownerAccepted;

    // TODO: JPA annotations, accessors.
}
