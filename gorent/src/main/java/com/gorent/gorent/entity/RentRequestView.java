package com.gorent.gorent.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Everything a rental page needs to show one request, seen by one viewer. */
public record RentRequestView(
        Long id,
        Long vehicleId,
        String vehicleName,
        String thumbnailURL,
        String renterUsername,
        String ownerUsername,
        boolean viewerIsOwner,
        boolean viewerIsRenter,
        String status,
        String rentalStatus,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal cost,
        String message,
        BigDecimal pickupLat,
        BigDecimal pickupLon,
        String city,
        LocalDateTime createdAt,
        Long returnRequestId,
        String returnStatus,
        BigDecimal dailyPrice,
        String returnType,
        LocalDate returnDate,
        BigDecimal returnFee,
        LocalDate extensionEnd,
        BigDecimal extensionCost,
        Long daysLeft,
        Long vehicleOwnerId,
        Long renterId,
        String declineReason,
        BigDecimal returnLat,
        BigDecimal returnLon) {
}
