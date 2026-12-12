package com.gorent.gorent.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A rental = request data + terms data. The terms' request reference is
 * replaced by the full RentRequestDetails.
 *
 * JPQL constructor expressions cannot build nested records, so the second
 * (flat) constructor takes the columns one by one and assembles the nested
 * parts itself. Repository queries use that constructor.
 */
public record RentalDetails(
        RentRequestDetails request,
        RentalTermsDetails terms
) {
    public RentalDetails(
            // --- request columns ---
            Long requestId,
            Long vehicleId,
            Long renterId,
            String requestStatus,
            String rentalStatus,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            // --- terms columns (requestId is shared) ---
            Long termId,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal agreedCost,
            BigDecimal pickupLat,
            BigDecimal pickupLon,
            String maintenanceTerms,
            LocalDateTime ownerAcceptAt,
            LocalDateTime renterAcceptAt) {
        this(
                new RentRequestDetails(requestId, vehicleId, renterId,
                        requestStatus, rentalStatus, createdAt, expiresAt),
                new RentalTermsDetails(termId, requestId, startDate, endDate,
                        agreedCost, pickupLat, pickupLon, maintenanceTerms,
                        ownerAcceptAt, renterAcceptAt));
    }
}
