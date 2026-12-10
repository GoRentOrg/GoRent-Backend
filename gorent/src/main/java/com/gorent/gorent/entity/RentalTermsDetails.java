package com.gorent.gorent.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** RentalTerms without entity references: the request becomes its id. */
public record RentalTermsDetails(
        Long termId,
        Long requestId,           // from RentRequest reference
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal agreedCost,
        BigDecimal pickupLat,
        BigDecimal pickupLon,
        String maintenanceTerms,
        LocalDateTime ownerAcceptAt,
        LocalDateTime renterAcceptAt
) { }
