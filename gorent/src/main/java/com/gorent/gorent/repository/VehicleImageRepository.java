package com.gorent.gorent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleImage;

@Repository
public interface VehicleImageRepository extends JpaRepository<VehicleImage, Long> {

    List<VehicleImage> findByVehicleIdOrderByThumbnailDesc(Long vehicleId);

    Optional<VehicleImage> findByVehicleIdAndThumbnail(Long vehicleId, Boolean thumbnail);

    // enforce the 5-image limit before inserting
    long countByVehicleId(Long vehicleId);

    boolean existsByVehicleIdAndThumbnail(Long vehicleId, Boolean thumbnail);
    boolean existsByVehicleAndThumbnail(Vehicle vehicle, Boolean thumbnail);
    boolean existsByVehicleAndThumbnailTrue(Vehicle vehicle);
    boolean existsByVehicleIdAndThumbnailTrue(Long vehicleId);
}
