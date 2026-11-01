package com.gorent.gorent.model;

/**
 * The lifecycle state of a {@link RentRequest} — the negotiation between a
 * renter who wants a vehicle and the owner who decides whether to rent it out.
 *
 * <p>A request starts as {@code PENDING} and ends in one of {@code DENIED},
 * {@code CANCELLED} or {@code COMPLETED}. It carries a one-week lifespan: if the
 * owner neither accepts nor denies within that window, the request is treated as
 * {@code DENIED} and the renter must send a new one. Implementations should
 * enforce that expiry (e.g. a scheduled sweep or a check on read).</p>
 *
 * <p>Typical flow:
 * <pre>
 *   PENDING --(owner denies / 1 week elapses)--> DENIED
 *   PENDING --(owner accepts, sets terms)-------> ACCEPTED
 *   ACCEPTED --(either party cancels)-----------> CANCELLED
 *   ACCEPTED --(both agree on final terms)------> COMPLETED  (vehicle becomes RENTED)
 * </pre></p>
 *
 * <p>Reference: SRS §3.1.5.1 (renting).</p>
 */
public enum RentRequestStatus {

    /** Sent by the renter, awaiting the owner's decision. The initial state. */
    PENDING,

    /**
     * Owner accepted and proposed terms (cost, duration, maintenance, pickup).
     * Terms may still be revised; any change requires both parties to re-agree.
     */
    ACCEPTED,

    /** Owner explicitly denied, or the one-week lifespan elapsed with no decision. */
    DENIED,

    /** Cancelled by the renter or the owner before the rental was finalized. */
    CANCELLED,

    /**
     * Both parties agreed on the final terms. This is terminal: a rental is
     * created and the vehicle moves to {@link VehicleStatus#RENTED}.
     */
    COMPLETED
}
