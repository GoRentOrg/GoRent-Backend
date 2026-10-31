package com.gorent.repository;

import com.gorent.model.Vehicle;
import com.gorent.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for {@link Vehicle}. Skeleton: declarations only.
 */
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByOwnerId(Long ownerId);

    List<Vehicle> findByOwnerIdAndStatus(Long ownerId, VehicleStatus status);

    List<Vehicle> findByStatus(VehicleStatus status);
}
