package com.gorent.gorent.service;

import com.gorent.gorent.model.RentRequest;

import java.util.List;

/**
 * The renting negotiation — the heart of GoRent, which every other feature
 * exists to support. It drives a {@link RentRequest} from a renter's first ask
 * through to a finalized rental.
 *
 * <p>The flow is a two-sided handshake:</p>
 * <pre>
 *   sendRentRequest   (renter) -> request is PENDING
 *   acceptRentRequest (owner)  -> owner proposes terms, request is ACCEPTED
 *   denyRentRequest   (owner)  -> request is DENIED
 *   agreeToTerms      (either) -> records that party's consent to current terms
 *                                 when BOTH have agreed -> COMPLETED, vehicle RENTED
 *   cancelRentRequest (either) -> request is CANCELLED
 * </pre>
 *
 * <p>Two rules implementations must keep:</p>
 * <ul>
 *   <li><b>Re-agreement on change.</b> If either side revises the terms, both
 *       consent flags reset — nobody is bound to terms they didn't see
 *       (SRS §3.1.5.1).</li>
 *   <li><b>One-week lifespan.</b> A request left unanswered for a week is treated
 *       as denied; enforce this on read or via a scheduled sweep.</li>
 * </ul>
 *
 * <p>Several methods take a {@code userId} and a request id: implementations must
 * verify that the user is actually the renter or owner on that request before
 * acting. Contract only (abstract methods, no logic). Reference: SRS §3.1.5.1.</p>
 */
public interface RentService {

    /**
     * Renter opens a rent request against a rentable vehicle. Created as
     * {@code PENDING} with a one-week expiry, and surfaced to the owner to act on
     * (SRS §3.1.5.1 steps 1–2).
     *
     * @param renterId  the user asking to rent
     * @param vehicleId the vehicle they want (must be rentable)
     * @return the created {@link RentRequest}
     */
    RentRequest sendRentRequest(Long renterId, Long vehicleId);

    /**
     * Owner accepts a request and sets or revises its terms (cost, duration,
     * maintenance, pickup). Moves the request to {@code ACCEPTED} and resets
     * consent so both parties agree to the new terms (SRS §3.1.5.1 step 5).
     *
     * @param ownerId   the vehicle owner (verified against the request)
     * @param requestId the request to accept
     * @param terms     the proposed terms to attach
     * @return the updated {@link RentRequest}
     */
    RentRequest acceptRentRequest(Long ownerId, Long requestId, RentRequest terms);

    /**
     * Owner denies a request outright (SRS §3.1.5.1 step 4).
     *
     * @param ownerId   the vehicle owner (verified against the request)
     * @param requestId the request to deny
     * @return the updated {@link RentRequest}
     */
    RentRequest denyRentRequest(Long ownerId, Long requestId);

    /**
     * Either party cancels a request before it is finalized
     * (SRS §3.1.5.1 step 6).
     *
     * @param userId    the renter or owner on the request (verified)
     * @param requestId the request to cancel
     * @return the updated {@link RentRequest}
     */
    RentRequest cancelRentRequest(Long userId, Long requestId);

    /**
     * Record that the calling party agrees to the request's current terms. When
     * both renter and owner have agreed, the rental is finalized: a
     * {@link com.gorent.gorent.model.Rental} is created and the vehicle becomes
     * {@link com.gorent.gorent.model.VehicleStatus#RENTED} (SRS §3.1.5.1 steps 7–8).
     *
     * @param userId    the renter or owner on the request (verified)
     * @param requestId the request being agreed to
     * @return the updated {@link RentRequest}
     */
    RentRequest agreeToTerms(Long userId, Long requestId);

    /**
     * List the rent requests relevant to a user — both those they sent as a
     * renter and those awaiting them as an owner — for the rent-requests page
     * (SRS §3.1.5.1 step 3).
     *
     * @param userId the user whose requests to list
     * @return the user's rent requests
     */
    List<RentRequest> getRequestsForUser(Long userId);
}
