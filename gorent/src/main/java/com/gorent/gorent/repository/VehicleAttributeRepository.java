package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleAttributeRepository extends JpaRepository<VehicleAttribute, Long> {

    List<VehicleAttribute> findByVehicleId(Long vehicleId);

    Optional<VehicleAttribute> findByVehicleIdAndAttributeName(Long vehicleId,
                                                                       String attributeName);

    // clean duplicate check instead of a unique-key exception
    boolean existsByVehicleIdAndAttributeName(Long vehicleId, String attributeName);
}
