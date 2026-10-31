package com.gorent.service;

import com.gorent.model.RentRequest;

import java.util.List;

/**
 * Renting flow: sending, accepting, denying and cancelling rent requests, and
 * negotiating terms between renter and owner (SRS 3.1.5.1).
 *
 * <p>Skeleton: abstract methods only. A rent request lives for one week; terms
 * changed by either party must be re-accepted by both (SRS 3.1.5.1).</p>
 */
public interface RentService {

    /** Renter sends a rent request for a rentable vehicle (SRS 3.1.5.1 step 1-2). */
    RentRequest sendRentRequest(Long renterId, Long vehicleId);

    /**
     * Owner accepts a request and sets/updates the terms (cost, duration,
     * maintenance, pickup location) (SRS 3.1.5.1 step 5).
     */
    RentRequest acceptRentRequest(Long ownerId, Long requestId, RentRequest terms);

    /** Owner denies a request (SRS 3.1.5.1 step 4). */
    RentRequest denyRentRequest(Long ownerId, Long requestId);

    /** Either party cancels a pending request (SRS 3.1.5.1 step 6). */
    RentRequest cancelRentRequest(Long userId, Long requestId);

    /**
     * Either party agrees to the current terms. When both have agreed the rental
     * is finalized and the vehicle becomes rented (SRS 3.1.5.1 step 7-8).
     */
    RentRequest agreeToTerms(Long userId, Long requestId);

    /** List rent requests addressed to or raised by a user (SRS 3.1.5.1 step 3). */
    List<RentRequest> getRequestsForUser(Long userId);
}
