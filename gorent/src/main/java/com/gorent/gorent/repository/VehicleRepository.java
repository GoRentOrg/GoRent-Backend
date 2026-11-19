package com.gorent.gorent.repository;

import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.Vehicle.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository
        extends JpaRepository<Vehicle, Long>,
        JpaSpecificationExecutor<Vehicle> {

    List<Vehicle> findByVehicleStatus(VehicleStatus status);

    // search(filters) is inherited via Specifications.
    // browse-by-location now joins owner -> street -> city in the
    // Specification, since location_city was dropped from vehicles.
}