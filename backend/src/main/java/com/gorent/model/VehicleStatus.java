package com.gorent.model;

/**
 * Rentable status of a vehicle (SRS 3.1.3.2, Figure 3).
 * A vehicle can only be in exactly one of these states at a time.
 */
public enum VehicleStatus {

    /** Listed and available for other users to rent. */
    RENTABLE,

    /** Owned but not currently offered for renting (default on creation, SRS 3.1.3.1). */
    NOT_RENTABLE,

    /** Currently rented by a renter. */
    RENTED
}
