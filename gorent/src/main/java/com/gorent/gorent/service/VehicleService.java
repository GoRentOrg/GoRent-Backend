package com.gorent.gorent.service;

import com.gorent.gorent.model.Vehicle;
import com.gorent.gorent.model.VehicleStatus;

import java.util.Map;

/**
 * The owner's side of the system: listing a vehicle, viewing it, editing the
 * parts that may change, toggling its rentable status, and deleting it.
 *
 * <p>Every mutating method here is an <em>owner-only</em> operation, so each
 * takes an {@code ownerId} that implementations must check against the vehicle's
 * real owner before doing anything — a user may only manage vehicles they own.
 * Two domain rules shape this contract:</p>
 * <ul>
 *   <li><b>Required fields are immutable.</b> Make/model/class/VIN/year/
 *       registration are set once at creation and can never be edited, so a
 *       listing can't morph into a different vehicle (SRS §3.1.3.3).
 *       {@link #editVehicle} only accepts the mutable fields.</li>
 *   <li><b>No changes while rented.</b> A vehicle that is
 *       {@link VehicleStatus#RENTED} cannot be edited or deleted; it must be
 *       returned first.</li>
 * </ul>
 *
 * <p>Contract only (abstract methods, no logic). Provide a Spring
 * {@code @Service} implementation. Reference: SRS §3.1.3.</p>
 */
public interface VehicleService {

    /**
     * List a new vehicle for an owner. The vehicle carries its required fields,
     * any optional advanced attributes, and at least one image. New listings are
     * created as {@link VehicleStatus#NOT_RENTABLE} so the owner can review
     * before offering it (SRS §3.1.3.1).
     *
     * @param ownerId the listing owner
     * @param vehicle the vehicle data to create
     * @return the persisted {@link Vehicle} with its generated id and status
     */
    Vehicle addVehicle(Long ownerId, Vehicle vehicle);

    /**
     * Fetch a single vehicle by id, for the vehicle page or dashboard
     * (SRS §3.1.3.2, §3.1.4.4).
     *
     * @param vehicleId the vehicle to load
     * @return the {@link Vehicle}
     */
    Vehicle getVehicle(Long vehicleId);

    /**
     * Apply a partial update to a vehicle's <em>mutable</em> parts only (images,
     * advanced attributes, rentable flag). Required fields are rejected. Not
     * permitted while the vehicle is rented (SRS §3.1.3.3).
     *
     * @param ownerId       the owner performing the edit (ownership is verified)
     * @param vehicleId     the vehicle to edit
     * @param changedFields map of mutable field name to new value
     * @return the updated {@link Vehicle}
     */
    Vehicle editVehicle(Long ownerId, Long vehicleId, Map<String, String> changedFields);

    /**
     * Change a vehicle's rentable status, e.g. to list it ({@code RENTABLE}) or
     * take it off the market ({@code NOT_RENTABLE}). Transitions into/out of
     * {@code RENTED} are driven by the rent/return flows, not this method
     * (SRS §3.1.3.2).
     *
     * @param ownerId   the owner (ownership is verified)
     * @param vehicleId the vehicle to update
     * @param newStatus the status to set
     * @return the updated {@link Vehicle}
     */
    Vehicle changeStatus(Long ownerId, Long vehicleId, VehicleStatus newStatus);

    /**
     * Delete a vehicle at the owner's request. Implementations block further
     * interaction with it, write an {@link com.gorent.gorent.model.ArchiveRecord} for
     * legal reasons, then remove the live listing (SRS §3.1.3.4). Not permitted
     * while the vehicle is rented.
     *
     * @param ownerId   the owner (ownership is verified)
     * @param vehicleId the vehicle to delete
     */
    void deleteVehicle(Long ownerId, Long vehicleId);
}
