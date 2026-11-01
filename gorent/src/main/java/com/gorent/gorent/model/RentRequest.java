package com.gorent.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * One renter's attempt to rent one vehicle, and the negotiation that follows.
 *
 * <p>A rent request is the back-and-forth that happens <em>before</em> a rental
 * exists. The renter opens it; the owner accepts (and proposes terms) or denies;
 * the two sides may revise terms until both agree. Only when both have agreed
 * does the system create a {@link Rental} and flip the vehicle to
 * {@link VehicleStatus#RENTED}.</p>
 *
 * <p><b>Two-sided agreement:</b> {@link #renterAccepted} and
 * {@link #ownerAccepted} track consent independently. Any change to the terms
 * must reset both flags, because a change invalidates a previous agreement —
 * both parties have to accept the <em>current</em> terms (SRS §3.1.5.1).</p>
 *
 * <p><b>Lifespan:</b> a request is only valid for one week ({@link #createdAt}
 * to {@link #expiresAt}). If the owner never responds, it is considered denied
 * and the renter must start over. Implementations are responsible for enforcing
 * this expiry.</p>
 *
 * <p>Reference: SRS §3.1.5.1 (renting). Skeleton — add JPA mapping and accessors.</p>
 */
public class RentRequest {

    private Long id;

    /** The vehicle the renter wants. */
    private Long vehicleId;

    /** The user asking to rent. */
    private Long renterId;

    /** The vehicle's owner, who decides on the request. */
    private Long ownerId;

    /** Where the request is in its lifecycle. Starts {@code PENDING}. */
    private RentRequestStatus status = RentRequestStatus.PENDING;

    // --- Negotiated terms (proposed by the owner, refined together) ---------

    /** Agreed rental price. */
    private BigDecimal cost;

    /** Agreed rental length in days. */
    private Integer durationDays;

    /** Who maintains the vehicle during the rental, and any related conditions. */
    private String maintenanceTerms;

    /** Where the renter collects the vehicle, if a pickup location applies. */
    private String pickupLocation;

    // --- Lifespan (one week) ------------------------------------------------

    /** When the request was opened. */
    private Instant createdAt;

    /** When the request auto-expires (createdAt + one week). */
    private Instant expiresAt;

    // --- Two-sided consent (reset whenever terms change) --------------------

    /** True once the renter has accepted the current terms. */
    private boolean renterAccepted;

    /** True once the owner has accepted the current terms. */
    private boolean ownerAccepted;

    // TODO: JPA annotations, accessors.
}
