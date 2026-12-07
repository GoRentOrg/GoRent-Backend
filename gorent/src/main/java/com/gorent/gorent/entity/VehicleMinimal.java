package com.gorent.gorent.entity;

import java.math.BigDecimal;

/** Browse/search/dashboard list item — the summary card shape. */
public record VehicleMinimal(
        Long vehicleId,
        String ownerUsername,
        String make,
        String model,
        BigDecimal baseDailyPrice,
        String categoryName
) { }