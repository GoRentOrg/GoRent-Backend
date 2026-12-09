package com.gorent.gorent.repository;

import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.Vehicle.VehicleStatus;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleMinimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository
        extends JpaRepository<Vehicle, Long>,
        JpaSpecificationExecutor<Vehicle> {

    // ---------- entity ----------

    List<Vehicle> findByVehicleStatus(VehicleStatus status);

    List<Vehicle> findByOwner_UserId(Long ownerId);

    // browse / location filter (SRS 3.1.4.1): owner -> street -> city join,
    // since location_city was dropped from vehicles
    @Query("SELECT v FROM Vehicle v WHERE v.vehicleStatus = :status " +
            "AND v.owner.street.city.cityId = :cityId")
    List<Vehicle> findByStatusAndCity(@Param("status") VehicleStatus status,
                                      @Param("cityId") Long cityId);

    // ---------- VehicleMinimal (browse / search results / dashboard) ----------

    @Query("SELECT new com.gorent.gorent.entity.VehicleMinimal(" +
            "v.vehicleId, o.username, v.make, v.model, v.baseDailyPrice, cat.name) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE v.vehicleStatus = com.gorent.gorent.entity.Vehicle$VehicleStatus.RENTABLE")
    List<VehicleMinimal> findAllRentableMinimal();

    @Query("SELECT new com.gorent.gorent.entity.VehicleMinimal(" +
            "v.vehicleId, o.username, v.make, v.model, v.baseDailyPrice, cat.name) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE v.vehicleId = :vehicleId")
    Optional<VehicleMinimal> findMinimalByVehicleId(@Param("vehicleId") Long vehicleId);

    @Query("SELECT new com.gorent.gorent.entity.VehicleMinimal(" +
            "v.vehicleId, o.username, v.make, v.model, v.baseDailyPrice, cat.name) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE v.owner.userId = :ownerId")
    List<VehicleMinimal> findMinimalByOwnerId(@Param("ownerId") Long ownerId);

    // browse by category and/or city (SRS 3.1.4.1)
    @Query("SELECT new com.gorent.gorent.entity.VehicleMinimal(" +
            "v.vehicleId, o.username, v.make, v.model, v.baseDailyPrice, cat.name) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE v.vehicleStatus = com.gorent.gorent.entity.Vehicle$VehicleStatus.RENTABLE " +
            "AND (:categoryId IS NULL OR cat.categoryId = :categoryId) " +
            "AND (:cityId IS NULL OR o.street.city.cityId = :cityId)")
    List<VehicleMinimal> findRentableMinimalByCategoryAndCity(
            @Param("categoryId") Long categoryId,
            @Param("cityId") Long cityId);

    // ---------- VehicleDetails (vehicle page) ----------

    @Query("SELECT new com.gorent.gorent.entity.VehicleDetails(" +
            "v.vehicleId, o.userId, o.username, cat.categoryId, cat.name, " +
            "v.make, v.model, v.ownershipYear, v.baseDailyPrice, " +
            "CAST(v.vehicleStatus AS string), v.description, " +
            "SIZE(v.images)) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE v.vehicleId = :vehicleId")
    Optional<VehicleDetails> findDetailsByVehicleId(@Param("vehicleId") Long vehicleId);

    // owner's fleet management view
    @Query("SELECT new com.gorent.gorent.entity.VehicleDetails(" +
            "v.vehicleId, o.userId, o.username, cat.categoryId, cat.name, " +
            "v.make, v.model, v.ownershipYear, v.baseDailyPrice, " +
            "CAST(v.vehicleStatus AS string), v.description, " +
            "SIZE(v.images)) " +
            "FROM Vehicle v JOIN v.owner o JOIN v.category cat " +
            "WHERE o.userId = :ownerId")
    List<VehicleDetails> findDetailsByOwnerId(@Param("ownerId") Long ownerId);




    // Row lock for every operation that changes occupied dates.
// Must be called inside a @Transactional method.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.vehicleId = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);



}