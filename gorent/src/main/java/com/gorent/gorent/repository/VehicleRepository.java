package com.gorent.gorent.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;

@Repository
public interface VehicleRepository
        extends JpaRepository<Vehicle, Long>,
        JpaSpecificationExecutor<Vehicle>, VehicleSearchRepository {

    @Query("""
        SELECT new com.gorent.gorent.entity.VehicleDetails(
            v.id, v.owner.id, v.owner.username, v.description, v.model, v.make, v.category.name, v.ownershipYear, v.baseDailyPrice, v.vehicleStatus
        )
        FROM Vehicle v
        WHERE v.id = :id
        """)
    Optional<VehicleDetails> findDetailsById(Long id);

    @Query("""
        SELECT new com.gorent.gorent.entity.VehicleSummary(
            v.id,
            v.owner.username,
            v.model,
            v.make,
            v.category.name,
            v.baseDailyPrice,
            (
                SELECT MIN(i.imagePath)
                FROM VehicleImage i
                WHERE i.vehicle.id = v.id AND i.thumbnail IS TRUE
            )
        )
        FROM Vehicle v
        WHERE v.id = :id
        """)
    Optional<VehicleSummary> findSummaryById(Long id);
    
    @Query("""
        SELECT new com.gorent.gorent.entity.VehicleSummary(
            v.id,
            v.owner.username,
            v.model,
            v.make,
            v.category.name,
            v.baseDailyPrice,
            (
                SELECT MIN(i.imagePath)
                FROM VehicleImage i
                WHERE i.vehicle.id = v.id AND i.thumbnail IS TRUE
            )
        )
        FROM Vehicle v
        WHERE v.vehicleStatus IN :inStatuses
        """)
    Page<VehicleSummary> findSummaries(Collection<Vehicle.VehicleStatus> inStatuses, Pageable pageable);
    
    boolean existsByOwnerIdAndId(Long userId, Long id);

    @Query("""
        SELECT new com.gorent.gorent.entity.VehicleSummary(
            v.id, v.owner.username, v.model, v.make, v.category.name, v.baseDailyPrice,
            (
                SELECT MIN(i.imagePath)
                FROM VehicleImage i
                WHERE i.vehicle.id = v.id AND i.thumbnail IS TRUE
            )
        )
        FROM Vehicle v
        WHERE v.owner.id = :uid AND v.vehicleStatus IN :inStatuses
        """)
    List<VehicleSummary> findSummariesByOwnerIdAndVehicleStatusIn(@Param("uid") Long userId, Collection<Vehicle.VehicleStatus> inStatuses);

    Long countByOwnerIdAndVehicleStatus(Long userId, Vehicle.VehicleStatus statues);
}