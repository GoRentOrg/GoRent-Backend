package com.gorent.model;

/**
 * Lifecycle status of a return request (SRS 3.1.5.3).
 */
public enum ReturnRequestStatus {

    /** Created by the renter, awaiting the owner's confirm/delay decision. */
    PENDING,

    /** Both owner and renter confirmed; the vehicle is returned. */
    CONFIRMED,

    /** Owner delayed/declined; after a week the request is marked not returned. */
    DELAYED,

    /** Cancelled before completion. */
    CANCELLED
}
