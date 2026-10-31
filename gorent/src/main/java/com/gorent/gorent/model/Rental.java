package com.gorent.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An active (or historical) rental — the agreement that exists once a
 * {@link RentRequest} has been accepted by both sides.
 *
 * <p>Where {@link RentRequest} models the <em>negotiation</em>, {@code Rental}
 * models the <em>result</em>: the vehicle is now in someone's hands under agreed
 * terms. This record is what the dashboard and the "rented vehicle" page read to
 * show remaining time and agreed cost (SRS §3.1.4.5, §3.1.5.2), and it is the
 * subject of the return flow.</p>
 *
 * <p><b>How it's used:</b> created when a rent request reaches
 * {@link RentRequestStatus#COMPLETED}. It stays {@link #active} until the vehicle
 * is returned (a confirmed {@link ReturnRequest}), at which point {@code active}
 * becomes {@code false} so the row remains for history without affecting the
 * dashboard's "currently rented" lists.</p>
 *
 * <p>Skeleton — add JPA mapping and accessors when implementing.</p>
 */
public class Rental {

    private Long id;

    /** The rented vehicle. */
    private Long vehicleId;

    /** The user renting it. */
    private Long renterId;

    /** The owner of the vehicle. */
    private Long ownerId;

    /** Final agreed price for the rental. */
    private BigDecimal agreedCost;

    /** Agreed length in days; used to compute the expected return date. */
    private Integer durationDays;

    /** When the rental started. */
    private Instant rentedOn;

    /** When the vehicle is due back (rentedOn + durationDays). */
    private Instant expectedReturn;

    /** Pickup/meetup location agreed for the handover, if any. */
    private String pickupLocation;

    /** True while the rental is ongoing; set false once the vehicle is returned. */
    private boolean active = true;

    // TODO: JPA annotations, accessors.
}
