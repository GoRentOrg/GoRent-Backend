package com.gorent.gorent.entity;

/** What the vehicle page needs to know about whoever is looking at it. */
public record ViewerInfo(
        boolean authenticated,
        Long userId,
        boolean renter,
        String requestStatus,
        Long requestId,
        Long cooldownEndsAtMillis) {
}
