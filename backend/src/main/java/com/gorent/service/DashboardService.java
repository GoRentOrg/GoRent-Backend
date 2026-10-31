package com.gorent.service;

import com.gorent.model.Vehicle;

import java.util.List;

/**
 * User dashboard: vehicles the user owns and vehicles they rent (SRS 3.1.4.5).
 *
 * <p>Skeleton: abstract methods only. Owned vehicles are split into rented,
 * not-rentable and not-rented; rented entries carry remaining time and agreed
 * cost (SRS 3.1.4.5).</p>
 */
public interface DashboardService {

    /** Vehicles the user is currently renting from others (SRS 3.1.4.5). */
    List<Vehicle> getRentedVehicles(Long userId);

    /** Vehicles owned by the user that are currently rented out. */
    List<Vehicle> getOwnedRentedVehicles(Long userId);

    /** Owned vehicles marked not-rentable. */
    List<Vehicle> getOwnedNotRentableVehicles(Long userId);

    /** Owned vehicles that are rentable but not currently rented. */
    List<Vehicle> getOwnedNotRentedVehicles(Long userId);
}
