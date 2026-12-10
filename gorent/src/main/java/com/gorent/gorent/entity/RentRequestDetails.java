package com.gorent.gorent.entity;

import java.time.LocalDateTime;

/** RentRequest without entity references: vehicle and renter become ids. */
public record RentRequestDetails(
        Long requestId,
        Long vehicleId,           // from Vehicle reference
        Long renterId,            // from UserAccount reference
        String requestStatus,     // enum name as String
        String rentalStatus,      // enum name as String, null until both parties accept
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) { }
