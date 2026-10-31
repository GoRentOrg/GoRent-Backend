package com.gorent.service;

import com.gorent.model.ReturnRequest;
import com.gorent.model.ReturnType;

import java.util.List;

/**
 * Returning flow: on-time, early and extension returns (SRS 3.1.5.3).
 *
 * <p>Skeleton: abstract methods only. On confirmation the vehicle is set to
 * not-rentable until the owner modifies it (SRS 3.1.5.3).</p>
 */
public interface ReturnService {

    /**
     * Renter initiates a return of the given type. For EXTENSION the owner
     * supplies extra cost and extra duration; for EARLY an early-return fee may
     * apply (SRS 3.1.5.3).
     */
    ReturnRequest initiateReturn(Long renterId, Long rentalId, ReturnType type);

    /** Owner or renter confirms the return; when both confirm it completes (SRS 3.1.5.3 step 4). */
    ReturnRequest confirmReturn(Long userId, Long returnRequestId);

    /** Owner delays/declines the return request (SRS 3.1.5.3 step 3). */
    ReturnRequest delayReturn(Long ownerId, Long returnRequestId);

    /**
     * Owner manually marks a vehicle as returned to reconcile a case where the
     * vehicle was physically returned but the system was not informed
     * (SRS 3.1.5.3 step 3).
     */
    ReturnRequest markReturned(Long ownerId, Long returnRequestId);

    /** List return requests addressed to or raised by a user. */
    List<ReturnRequest> getReturnRequestsForUser(Long userId);
}
