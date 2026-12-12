package com.gorent.gorent.entity;

import java.math.BigDecimal;

public record VehicleSummary(
    Long id,
    String username,
    String model, 
    String make,
    String categoryName,
    BigDecimal baseDailyPrice,
    String thumbnailURL,
    String cityName,
    String nickname) {

    /** Used where the city is not needed. */
    public VehicleSummary(Long id, String username, String model, String make, String categoryName,
            BigDecimal baseDailyPrice, String thumbnailURL) {
        this(id, username, model, make, categoryName, baseDailyPrice, thumbnailURL, null, null);
    }

    public VehicleSummary(Long id, String username, String model, String make, String categoryName,
            BigDecimal baseDailyPrice, String thumbnailURL, String cityName) {
        this(id, username, model, make, categoryName, baseDailyPrice, thumbnailURL, cityName, null);
    }

    /** The query returns the stored file name; expose it as a URL the browser can load. */
    public VehicleSummary {
        if (thumbnailURL != null && !thumbnailURL.isBlank() && !thumbnailURL.startsWith("/")) {
            thumbnailURL = "/vehicle-images/" + thumbnailURL.trim();
        }
    }
}