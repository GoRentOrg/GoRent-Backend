package com.gorent.gorent.service;

import com.gorent.gorent.model.Vehicle;

import java.util.List;

/**
 * The read model behind a user's dashboard — the at-a-glance page of the
 * vehicles they rent from others and the vehicles they own.
 *
 * <p>The SRS splits the dashboard into clear buckets, and this interface exposes
 * one query per bucket so the controller can assemble the page without any
 * filtering logic of its own:</p>
 * <ul>
 *   <li>{@link #getRentedVehicles} — vehicles the user is renting from others.</li>
 *   <li>{@link #getOwnedRentedVehicles} — the user's own vehicles currently out
 *       on rent.</li>
 *   <li>{@link #getOwnedNotRentableVehicles} — owned, taken off the market.</li>
 *   <li>{@link #getOwnedNotRentedVehicles} — owned, listed but idle.</li>
 * </ul>
 *
 * <p>For rented vehicles (either direction) the UI also shows remaining time and
 * agreed cost; that data lives on the backing {@link com.gorent.gorent.model.Rental}
 * and can be joined in by the implementation. Contract only (abstract methods,
 * no logic). Reference: SRS §3.1.4.5.</p>
 */
public interface DashboardService {

    /**
     * Vehicles the user is currently renting from other owners.
     *
     * @param userId the dashboard owner
     * @return the vehicles rented by this user
     */
    List<Vehicle> getRentedVehicles(Long userId);

    /**
     * The user's own vehicles that are currently rented out to someone else.
     *
     * @param userId the dashboard owner
     * @return the owned vehicles currently on rent
     */
    List<Vehicle> getOwnedRentedVehicles(Long userId);

    /**
     * The user's own vehicles marked not-rentable (taken off the market).
     *
     * @param userId the dashboard owner
     * @return the owned, not-rentable vehicles
     */
    List<Vehicle> getOwnedNotRentableVehicles(Long userId);

    /**
     * The user's own vehicles that are rentable but not currently rented.
     *
     * @param userId the dashboard owner
     * @return the owned, listed-but-idle vehicles
     */
    List<Vehicle> getOwnedNotRentedVehicles(Long userId);
}
