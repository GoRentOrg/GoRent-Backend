package com.gorent.model;

/**
 * Lifecycle status of a rent request (SRS 3.1.5.1).
 * A request has a lifespan of one week; if left unchanged it becomes DENIED.
 */
public enum RentRequestStatus {

    /** Sent by the renter, awaiting the owner's decision. */
    PENDING,

    /** Owner accepted; terms are being negotiated/confirmed by both parties. */
    ACCEPTED,

    /** Owner denied, or the one-week lifespan elapsed without a decision. */
    DENIED,

    /** Cancelled by the renter or owner before completion. */
    CANCELLED,

    /** Both parties agreed on terms; the vehicle is now rented. */
    COMPLETED
}
