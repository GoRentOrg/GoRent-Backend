package com.gorent.gorent.repository;

import com.gorent.gorent.entity.VehicleAvailabilityBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VehicleAvailabilityBlockRepository
        extends JpaRepository<VehicleAvailabilityBlock, Long> {

    List<VehicleAvailabilityBlock> findByVehicle_VehicleId(Long vehicleId);

    // Same inclusive-date logic as RentRequestRepository.findConflictingRentals.
    // Call inside the vehicle row-lock transaction.
    @Query("SELECT COUNT(b) > 0 FROM VehicleAvailabilityBlock b " +
            "WHERE b.vehicle.vehicleId = :vehicleId " +
            "AND b.startDate <= :endDate AND b.endDate >= :startDate")
    boolean existsOverlap(@Param("vehicleId") Long vehicleId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate);
}