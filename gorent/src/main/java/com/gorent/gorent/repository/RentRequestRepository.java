package com.gorent.gorent.repository;

import com.gorent.gorent.model.RentRequest;
import com.gorent.gorent.model.RentRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link RentRequest}. Spring Data derives the implementation
 * from the method names at runtime.
 *
 * <p>The finders back the rent-requests page (by renter and by owner) and let
 * the rent flow answer "does this vehicle already have a live request in state
 * X?" — useful when guarding against duplicate or conflicting requests.</p>
 */
public interface RentRequestRepository extends JpaRepository<RentRequest, Long> {

    /** Requests a user sent as a renter. */
    List<RentRequest> findByRenterId(Long renterId);

    /** Requests awaiting a user as the vehicle owner. */
    List<RentRequest> findByOwnerId(Long ownerId);

    /** Requests on a vehicle in a given state (e.g. existing PENDING/ACCEPTED). */
    List<RentRequest> findByVehicleIdAndStatus(Long vehicleId, RentRequestStatus status);
}
