package com.gorent.gorent.entity;

import java.math.BigDecimal;

import com.gorent.gorent.entity.Vehicle.VehicleStatus;

public record VehicleDetails(
        Long id,
        Long userId,
        String username,
        String description,
        String model,
        String make,
        String category,
        Integer ownershipYear,
        BigDecimal baseDailyPrice,
        VehicleStatus vehicleStatus,
        String cityName,
        String landmark,
        Long cityId) {
}