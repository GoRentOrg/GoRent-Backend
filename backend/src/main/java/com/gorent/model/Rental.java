package com.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An active rental created once a rent request is completed and both parties
 * agree (SRS 3.1.5.1 step 8). Drives the dashboard and the rented vehicle page
 * (SRS 3.1.4.5, 3.1.5.2).
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors.</p>
 */
public class Rental {

    private Long id;

    private Long vehicleId;
    private Long renterId;
    private Long ownerId;

    private BigDecimal agreedCost;
    private Integer durationDays;

    private Instant rentedOn;
    private Instant expectedReturn;
    private String pickupLocation;

    private boolean active = true;

    // TODO: JPA annotations, accessors.
}
