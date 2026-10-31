package com.gorent.gorent.repository;

import com.gorent.gorent.model.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link ReturnRequest}. Spring Data derives the implementation
 * from the method names at runtime.
 *
 * <p>The finders back the return-requests page (by renter and by owner) and let
 * the return flow locate the request tied to a specific rental.</p>
 */
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    /** Return requests a user raised as a renter. */
    List<ReturnRequest> findByRenterId(Long renterId);

    /** Return requests awaiting a user as the vehicle owner. */
    List<ReturnRequest> findByOwnerId(Long ownerId);

    /** The return request(s) for a particular rental. */
    List<ReturnRequest> findByRentalId(Long rentalId);
}
