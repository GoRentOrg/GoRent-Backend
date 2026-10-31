package com.gorent.gorent.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A renter's request to end (or extend) an active {@link Rental}.
 *
 * <p>Returning mirrors renting: it is a two-sided request that both parties
 * confirm. What differs is the {@link #type}, which decides the extra terms and
 * the final cost:</p>
 * <ul>
 *   <li>{@link ReturnType#ON_TIME} — no extra fields; both sides just confirm.</li>
 *   <li>{@link ReturnType#EARLY} — {@link #earlyReturnFee} may apply and the cost
 *       is pro-rated for the days actually used.</li>
 *   <li>{@link ReturnType#EXTENSION} — {@link #extraCost} and
 *       {@link #extendDurationDays} describe only the <em>added</em> days; the
 *       rental is prolonged rather than closed.</li>
 * </ul>
 *
 * <p><b>Reconciliation:</b> if the owner never confirms, the renter can delay;
 * after a week the request is marked not returned. Because the physical handover
 * can happen without anyone pressing a button, the owner always keeps a manual
 * "mark as returned" path so the system can be brought back in line with reality
 * (SRS §3.1.5.3).</p>
 *
 * <p>On a confirmed return the vehicle becomes
 * {@link VehicleStatus#NOT_RENTABLE} until the owner relists it. Skeleton — add
 * JPA mapping and accessors when implementing.</p>
 */
public class ReturnRequest {

    private Long id;

    /** The rental being returned. */
    private Long rentalId;

    /** Convenience reference to the vehicle under that rental. */
    private Long vehicleId;

    /** The renter returning the vehicle. */
    private Long renterId;

    /** The owner receiving it back. */
    private Long ownerId;

    /** Which kind of return this is; fixed at creation. */
    private ReturnType type;

    /** Where the request is in its lifecycle. Starts {@code PENDING}. */
    private ReturnRequestStatus status = ReturnRequestStatus.PENDING;

    // --- EARLY return ------------------------------------------------------

    /** Fee charged for returning before the agreed end date, if any. */
    private BigDecimal earlyReturnFee;

    // --- EXTENSION ---------------------------------------------------------

    /** Extra charge for the additional days only (not the whole rental). */
    private BigDecimal extraCost;

    /** Number of additional days the rental is extended by. */
    private Integer extendDurationDays;

    /** Pickup/meetup location for the handover back, if any. */
    private String pickupLocation;

    // --- Lifespan & two-sided consent --------------------------------------

    /** When the return request was opened. */
    private Instant createdAt;

    /** When it auto-expires if left unconfirmed (createdAt + one week). */
    private Instant expiresAt;

    /** True once the renter has confirmed the return. */
    private boolean renterConfirmed;

    /** True once the owner has confirmed the return. */
    private boolean ownerConfirmed;

    // TODO: JPA annotations, accessors.
}
