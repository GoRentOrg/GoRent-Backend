package com.gorent.service;

import com.gorent.model.Vehicle;
import com.gorent.model.VehicleStatus;

import java.util.Map;

/**
 * Vehicle owner operations: adding, viewing, editing and deleting vehicles
 * (SRS 3.1.3).
 *
 * <p>Skeleton: abstract methods only. Required fields are immutable after
 * creation; only the owner may edit, and not while the vehicle is rented
 * (SRS 3.1.3.3).</p>
 */
public interface VehicleService {

    /**
     * Add a new vehicle for the given owner. Required fields plus optional
     * advanced attributes and at least one image (SRS 3.1.3.1). New vehicles
     * start as {@link VehicleStatus#NOT_RENTABLE}.
     */
    Vehicle addVehicle(Long ownerId, Vehicle vehicle);

    /** Fetch a vehicle by id (SRS 3.1.3.2 / 3.1.4.4). */
    Vehicle getVehicle(Long vehicleId);

    /**
     * Edit mutable information of a vehicle (images, extra attributes, rentable
     * flag). Required fields cannot change (SRS 3.1.3.3). Not allowed while the
     * vehicle is rented.
     */
    Vehicle editVehicle(Long ownerId, Long vehicleId, Map<String, String> changedFields);

    /** Change the rentable status of a vehicle (SRS 3.1.3.2). */
    Vehicle changeStatus(Long ownerId, Long vehicleId, VehicleStatus newStatus);

    /**
     * Delete a vehicle on the owner's request. Blocks further interaction and
     * creates an archive record (SRS 3.1.3.4).
     */
    void deleteVehicle(Long ownerId, Long vehicleId);
}
