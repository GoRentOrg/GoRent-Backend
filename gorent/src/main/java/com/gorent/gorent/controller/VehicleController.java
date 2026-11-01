package com.gorent.gorent.controller;

import com.gorent.gorent.dto.VehicleStatusUpdate;
import com.gorent.gorent.model.Vehicle;
import com.gorent.gorent.service.VehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * HTTP endpoints for the vehicle-owner operations — listing, viewing, editing,
 * status changes and deletion — backed by {@link VehicleService} (SRS §3.1.3).
 *
 * <p>Mutating endpoints take an {@code ownerId} for now; ownership is verified by
 * the service, and this should later come from the authenticated principal.</p>
 */
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    /** List a new vehicle for an owner (created as NOT_RENTABLE). */
    @PostMapping
    public ResponseEntity<Vehicle> addVehicle(
            @RequestParam Long ownerId,
            @RequestBody Vehicle vehicle) {
        Vehicle created = vehicleService.addVehicle(ownerId, vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Fetch a single vehicle by id. */
    @GetMapping("/{vehicleId}")
    public ResponseEntity<Vehicle> getVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(vehicleService.getVehicle(vehicleId));
    }

    /** Partially update a vehicle's mutable fields (required fields are rejected). */
    @PatchMapping("/{vehicleId}")
    public ResponseEntity<Vehicle> editVehicle(
            @PathVariable Long vehicleId,
            @RequestParam Long ownerId,
            @RequestBody Map<String, String> changedFields) {
        return ResponseEntity.ok(vehicleService.editVehicle(ownerId, vehicleId, changedFields));
    }

    /** Change a vehicle's rentable status. */
    @PatchMapping("/{vehicleId}/status")
    public ResponseEntity<Vehicle> changeStatus(
            @PathVariable Long vehicleId,
            @RequestParam Long ownerId,
            @RequestBody VehicleStatusUpdate update) {
        return ResponseEntity.ok(vehicleService.changeStatus(ownerId, vehicleId, update.status()));
    }

    /** Delete a vehicle (archived first); not allowed while rented. */
    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<Void> deleteVehicle(
            @PathVariable Long vehicleId,
            @RequestParam Long ownerId) {
        vehicleService.deleteVehicle(ownerId, vehicleId);
        return ResponseEntity.noContent().build();
    }
}
