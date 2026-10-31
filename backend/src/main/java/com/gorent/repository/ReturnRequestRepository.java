package com.gorent.repository;

import com.gorent.model.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for {@link ReturnRequest}. Skeleton: declarations only.
 */
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    List<ReturnRequest> findByRenterId(Long renterId);

    List<ReturnRequest> findByOwnerId(Long ownerId);

    List<ReturnRequest> findByRentalId(Long rentalId);
}
