package com.gorent.gorent.entity;

import com.gorent.gorent.entity.Vehicle.VehicleStatus;

public record UserVehicle(
    Long id,
    String model,
    String make,
    String category,
    String description,
    String renterName,
    VehicleStatus vehicleStatus,
    String imageURL
) {}
