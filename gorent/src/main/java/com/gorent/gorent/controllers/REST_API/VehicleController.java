package com.gorent.gorent.controllers.REST_API;

import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.services.VehicleService;

import jakarta.validation.constraints.PositiveOrZero;

@RestController 
@RequestMapping("/api/vehicle")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<VehicleDetails> getVehicle(@PathVariable ("id") @PositiveOrZero Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicle(vehicleId));
    }

    @GetMapping("/get-short/{id}")
    public ResponseEntity<VehicleSummary> getVehicleShort(@PathVariable ("id") @PositiveOrZero  Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicleSummary(vehicleId));
    }

    @GetMapping ("/get")
    public PagedModel<VehicleSummary> getVehicles(@RequestParam(defaultValue = "0") @PositiveOrZero int page){
        return new PagedModel<>(vehicleService.getVehicleSummaries(page));
    }
}
