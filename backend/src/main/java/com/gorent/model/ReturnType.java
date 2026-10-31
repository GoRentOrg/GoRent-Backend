package com.gorent.model;

/**
 * Type of a return request (SRS 3.1.5.3).
 */
public enum ReturnType {

    /** Returned when the rent period is done. */
    ON_TIME,

    /** Returned before the expected time; may incur an early return fee. */
    EARLY,

    /** Rent period extended; adds extra cost and extra duration. */
    EXTENSION
}
