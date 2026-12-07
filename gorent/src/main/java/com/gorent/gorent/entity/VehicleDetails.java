package com.gorent.gorent.entity;

import java.math.BigDecimal;

/** Full vehicle snapshot; category and owner flattened to name/username. */
public record VehicleDetails(
        Long vehicleId,
        Long ownerId,
        String ownerUsername,      // flattened from UserAccount
        Long categoryId,
        String categoryName,      // flattened from VehicleCategory
        String make,
        String model,
        Integer ownershipYear,
        BigDecimal baseDailyPrice,
        String vehicleStatus,      // enum name as String
        String description,
        long imageCount
) { }