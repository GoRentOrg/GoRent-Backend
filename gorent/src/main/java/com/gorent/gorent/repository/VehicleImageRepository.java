package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleImageRepository extends JpaRepository<VehicleImage, Long> {

    // gallery order (display_order is 1..5)
    List<VehicleImage> findByVehicleIdOrderByDisplayOrderAsc(Long vehicleId);

    Optional<VehicleImage> findByVehicleIdAndDisplayOrder(Long vehicleId,
                                                                  Integer displayOrder);

    // enforce the 5-image limit before inserting
    long countByVehicleId(Long vehicleId);

    boolean existsByVehicleIdAndDisplayOrder(Long vehicleId, Integer displayOrder);
}
