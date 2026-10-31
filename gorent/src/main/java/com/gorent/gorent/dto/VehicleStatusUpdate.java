package com.gorent.gorent.dto;

import com.gorent.gorent.model.VehicleStatus;

/**
 * Request body for changing a vehicle's rentable status (SRS §3.1.3.2).
 *
 * @param status the new status to set
 */
public record VehicleStatusUpdate(VehicleStatus status) {
}
