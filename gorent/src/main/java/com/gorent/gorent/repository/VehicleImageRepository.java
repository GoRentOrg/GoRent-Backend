package com.gorent.gorent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.VehicleImage;

@Repository
public interface VehicleImageRepository extends JpaRepository<VehicleImage, Long> {

    // gallery order (display_order is 1..5)
    List<VehicleImage> findByVehicleIdOrderByThumbnailDesc(Long vehicleId);

    Optional<VehicleImage> findByVehicleIdAndThumbnail(Long vehicleId, Boolean thumbnail);

    // enforce the 5-image limit before inserting
    long countByVehicleId(Long vehicleId);

    boolean existsByVehicleIdAndThumbnail(Long vehicleId, Boolean thumbnail);
}
