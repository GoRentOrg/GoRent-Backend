package com.gorent.repository;

import com.gorent.model.RentRequest;
import com.gorent.model.RentRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for {@link RentRequest}. Skeleton: declarations only.
 */
public interface RentRequestRepository extends JpaRepository<RentRequest, Long> {

    List<RentRequest> findByRenterId(Long renterId);

    List<RentRequest> findByOwnerId(Long ownerId);

    List<RentRequest> findByVehicleIdAndStatus(Long vehicleId, RentRequestStatus status);
}
