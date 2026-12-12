package com.gorent.gorent.entity;

import java.math.BigDecimal;

/** One car on the map page: what is shown in the pin's popup, plus the city it sits in. */
public record VehicleMapPin(
        Long id,
        String make,
        String model,
        String categoryName,
        BigDecimal baseDailyPrice,
        String cityName,
        String landmark,
        String thumbnailURL) {

    public VehicleMapPin {
        if (thumbnailURL != null && !thumbnailURL.isBlank() && !thumbnailURL.startsWith("/")) {
            thumbnailURL = "/vehicle-images/" + thumbnailURL.trim();
        }
    }
}
