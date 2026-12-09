package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleReviewRepository extends JpaRepository<VehicleReview, Long> {

    // clean "already reviewed" check instead of a unique-key exception
    boolean existsByRequest_RequestId(Long requestId);

    Page<VehicleReview> findByVehicle_VehicleIdOrderByCreatedAtDesc(Long vehicleId,
                                                                    Pageable pageable);

    long countByVehicle_VehicleId(Long vehicleId);

    // null when the vehicle has no reviews yet
    @Query("SELECT AVG(r.rating) FROM VehicleReview r WHERE r.vehicle.vehicleId = :vehicleId")
    Double findAverageRatingByVehicleId(@Param("vehicleId") Long vehicleId);
}