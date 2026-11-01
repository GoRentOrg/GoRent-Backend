package com.gorent.gorent.controller;

import com.gorent.gorent.model.Vehicle;
import com.gorent.gorent.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP endpoints for the user dashboard — the vehicles a user rents and the
 * buckets of vehicles they own — backed by {@link DashboardService} (SRS §3.1.4.5).
 *
 * <p>The {@code userId} path variable stands in for the authenticated user until
 * Spring Security is wired up.</p>
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** Vehicles the user is currently renting from others. */
    @GetMapping("/{userId}/rented")
    public ResponseEntity<List<Vehicle>> rented(@PathVariable Long userId) {
        return ResponseEntity.ok(dashboardService.getRentedVehicles(userId));
    }

    /** The user's own vehicles currently rented out. */
    @GetMapping("/{userId}/owned/rented")
    public ResponseEntity<List<Vehicle>> ownedRented(@PathVariable Long userId) {
        return ResponseEntity.ok(dashboardService.getOwnedRentedVehicles(userId));
    }

    /** The user's own vehicles marked not-rentable. */
    @GetMapping("/{userId}/owned/not-rentable")
    public ResponseEntity<List<Vehicle>> ownedNotRentable(@PathVariable Long userId) {
        return ResponseEntity.ok(dashboardService.getOwnedNotRentableVehicles(userId));
    }

    /** The user's own vehicles that are rentable but not currently rented. */
    @GetMapping("/{userId}/owned/not-rented")
    public ResponseEntity<List<Vehicle>> ownedNotRented(@PathVariable Long userId) {
        return ResponseEntity.ok(dashboardService.getOwnedNotRentedVehicles(userId));
    }
}
