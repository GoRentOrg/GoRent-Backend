package com.gorent.gorent.entity;

import java.math.BigDecimal;

public record VehicleSummary(
    Long id,
    String username,
    String model, 
    String make,
    String categoryName,
    BigDecimal baseDailyPrice,
    String thumbnailURL) {
}