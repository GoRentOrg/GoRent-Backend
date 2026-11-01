package com.gorent.gorent.model;

/**
 * The rentable state of a {@link Vehicle}.
 *
 * <p>A vehicle is always in exactly one of these states — they are mutually
 * exclusive, never combined. The status drives almost every decision in the
 * system: whether a vehicle appears in browse/search results, whether a renter
 * may send a rent request, and whether the owner is allowed to edit it.</p>
 *
 * <p>Typical lifecycle:
 * <pre>
 *   NOT_RENTABLE  --(owner lists it)-->      RENTABLE
 *   RENTABLE      --(rent completed)-->       RENTED
 *   RENTED        --(vehicle returned)-->     NOT_RENTABLE
 * </pre>
 * A returned vehicle deliberately lands back on {@code NOT_RENTABLE} so the
 * owner can review it before offering it again.</p>
 *
 * <p>Reference: SRS §3.1.3.2 and Figure 3 (vehicle status states).</p>
 */
public enum VehicleStatus {

    /** Listed and available for other users to rent; shown in browse/search. */
    RENTABLE,

    /**
     * Owned but not offered for renting. This is the state a vehicle is created
     * in (so the owner can finish/verify the listing first) and the state it
     * returns to after a rental ends.
     */
    NOT_RENTABLE,

    /**
     * Currently rented by a renter. The owner cannot edit or delete the vehicle
     * while it is in this state; it must be returned first.
     */
    RENTED
}
