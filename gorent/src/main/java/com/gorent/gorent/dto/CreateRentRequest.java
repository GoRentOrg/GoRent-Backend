package com.gorent.gorent.dto;

/**
 * Request body for a renter opening a rent request on a vehicle (SRS §3.1.5.1).
 *
 * @param renterId  the user asking to rent
 * @param vehicleId the vehicle they want (must be rentable)
 */
public record CreateRentRequest(Long renterId, Long vehicleId) {
}
