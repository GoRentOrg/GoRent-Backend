package com.gorent.gorent.service;

import com.gorent.gorent.model.ReturnRequest;
import com.gorent.gorent.model.ReturnType;

import java.util.List;

/**
 * The returning flow — how an active rental is brought to an end (or extended).
 * It mirrors {@link RentService}: a two-sided request that both parties confirm,
 * but with three variants selected by {@link ReturnType}:
 *
 * <ul>
 *   <li><b>On time</b> — returned as agreed; a straight confirm on both sides.</li>
 *   <li><b>Early</b> — returned before the end date; an early-return fee may
 *       apply and the cost is pro-rated.</li>
 *   <li><b>Extension</b> — the renter keeps it longer; the owner sets extra cost
 *       and extra duration and the rental is prolonged instead of closed.</li>
 * </ul>
 *
 * <p><b>Reconciliation matters here.</b> The physical handover can happen without
 * anyone confirming in the app, so the contract includes a manual
 * {@link #markReturned} for the owner to set reality straight, and a
 * {@link #delayReturn} path for when the owner can't confirm yet (SRS §3.1.5.3).
 * On a confirmed non-extension return, the vehicle becomes
 * {@link com.gorent.gorent.model.VehicleStatus#NOT_RENTABLE} until the owner relists
 * it.</p>
 *
 * <p>Methods take a {@code userId}: implementations verify the caller is the
 * renter or owner on the rental/request. Contract only (abstract methods, no
 * logic). Reference: SRS §3.1.5.3.</p>
 */
public interface ReturnService {

    /**
     * Renter starts a return of the given type against an active rental. For
     * {@link ReturnType#EXTENSION} the owner later supplies the extra cost and
     * duration; for {@link ReturnType#EARLY} an early-return fee may apply
     * (SRS §3.1.5.3).
     *
     * @param renterId the renter returning the vehicle (verified)
     * @param rentalId the active rental being returned
     * @param type     the kind of return
     * @return the created {@link ReturnRequest}
     */
    ReturnRequest initiateReturn(Long renterId, Long rentalId, ReturnType type);

    /**
     * Record the caller's confirmation of a return. When both owner and renter
     * have confirmed, the return completes and the vehicle status is updated
     * (SRS §3.1.5.3 step 4).
     *
     * @param userId          the renter or owner on the request (verified)
     * @param returnRequestId the request to confirm
     * @return the updated {@link ReturnRequest}
     */
    ReturnRequest confirmReturn(Long userId, Long returnRequestId);

    /**
     * Owner delays/declines a return request they can't confirm yet. The request
     * is kept; if still unresolved after a week it is marked not returned
     * (SRS §3.1.5.3 step 3).
     *
     * @param ownerId         the vehicle owner (verified)
     * @param returnRequestId the request to delay
     * @return the updated {@link ReturnRequest}
     */
    ReturnRequest delayReturn(Long ownerId, Long returnRequestId);

    /**
     * Owner manually marks a vehicle as returned, to reconcile the case where it
     * was handed back physically but never confirmed in the system
     * (SRS §3.1.5.3 step 3).
     *
     * @param ownerId         the vehicle owner (verified)
     * @param returnRequestId the request to settle
     * @return the updated {@link ReturnRequest}
     */
    ReturnRequest markReturned(Long ownerId, Long returnRequestId);

    /**
     * List the return requests relevant to a user — those they raised as a renter
     * and those awaiting them as an owner.
     *
     * @param userId the user whose return requests to list
     * @return the user's return requests
     */
    List<ReturnRequest> getReturnRequestsForUser(Long userId);
}
