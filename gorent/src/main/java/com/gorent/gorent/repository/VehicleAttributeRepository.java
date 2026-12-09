package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleAttributeRepository extends JpaRepository<VehicleAttribute, Long> {

    List<VehicleAttribute> findByVehicle_VehicleId(Long vehicleId);

    Optional<VehicleAttribute> findByVehicle_VehicleIdAndAttributeName(Long vehicleId,
                                                                       String attributeName);

    // clean duplicate check instead of a unique-key exception
    boolean existsByVehicle_VehicleIdAndAttributeName(Long vehicleId, String attributeName);
}
