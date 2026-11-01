package com.gorent.gorent.model;

/**
 * The lifecycle state of a {@link ReturnRequest}.
 *
 * <p>Like a rent request, a return request needs both parties to confirm before
 * it takes effect. If the owner does not confirm, the renter can delay; after a
 * week an unconfirmed request is marked as not returned, but the system still
 * provides a manual way for the owner to reconcile a vehicle that was physically
 * handed back without being confirmed in the app.</p>
 *
 * <p>Typical flow:
 * <pre>
 *   PENDING --(both confirm)------------> CONFIRMED  (vehicle becomes NOT_RENTABLE)
 *   PENDING --(owner delays/declines)---> DELAYED
 *   PENDING --(cancelled)---------------> CANCELLED
 * </pre></p>
 *
 * <p>Reference: SRS §3.1.5.3 (returning).</p>
 */
public enum ReturnRequestStatus {

    /** Created by the renter, awaiting the owner's confirm-or-delay decision. */
    PENDING,

    /**
     * Both owner and renter confirmed the return. Terminal: the vehicle is
     * returned and set to {@link VehicleStatus#NOT_RENTABLE} until the owner
     * decides to list it again.
     */
    CONFIRMED,

    /**
     * The owner delayed or declined. The request is not deleted immediately;
     * after a week it is marked not returned, and the owner retains a manual
     * "mark as returned" path to fix a mismatch with reality.
     */
    DELAYED,

    /** Cancelled before completion. */
    CANCELLED
}
