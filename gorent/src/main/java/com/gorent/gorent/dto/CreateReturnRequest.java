package com.gorent.gorent.dto;

import com.gorent.gorent.model.ReturnType;

/**
 * Request body for a renter initiating a return against an active rental
 * (SRS §3.1.5.3).
 *
 * @param renterId the renter returning the vehicle
 * @param rentalId the active rental being returned
 * @param type     the kind of return (on time, early, extension)
 */
public record CreateReturnRequest(Long renterId, Long rentalId, ReturnType type) {
}
