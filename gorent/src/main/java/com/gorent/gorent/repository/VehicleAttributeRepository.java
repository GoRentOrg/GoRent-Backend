package com.gorent.gorent.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleAttributeDetails;

@Repository
public interface VehicleAttributeRepository extends JpaRepository<VehicleAttribute, Long> {

    List<VehicleAttribute> findByVehicleId(Long vehicleId);

    @Query ("""
        SELECT new com.gorent.gorent.entity.VehicleAttributeDetails(
            va.attributeId, va.vehicle.id, va.attributeName, va.valueText, va.valueNumber, va.unit
        )
        FROM VehicleAttribute va
        WHERE va.vehicle.id = :vehicleId
        """)
    List<VehicleAttributeDetails> findVehicleAttributeDetailsByVehicleId(Long vehicleId);

    List<VehicleAttribute> findByVehicleIdAndAttributeName(Long vehicleId, String attributeName);

    @Query ("""
        SELECT new com.gorent.gorent.entity.VehicleAttributeDetails(
            va.attributeId, va.vehicle.id, va.attributeName, va.valueText, va.valueNumber, va.unit
        )
        FROM VehicleAttribute va
        WHERE va.vehicle.id = :vehicleId AND va.attributeName = :attributeName
        """)
    List<VehicleAttributeDetails> findVehicleAttributeDetailsByVehicleIdAndAttributeName(Long vehicleId, String attributeName);

    // clean duplicate check instead of a unique-key exception
    boolean existsByVehicleIdAndAttributeName(Long vehicleId, String attributeName);

    Long countByVehicleIdAndAttributeName(Long vehicleId, String attributeName);

    Long countByVehicleId(Long vehicleId);
}
