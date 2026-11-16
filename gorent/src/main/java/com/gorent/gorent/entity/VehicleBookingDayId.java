package com.gorent.gorent.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class VehicleBookingDayId implements Serializable {

    private Long vehicleId;
    private LocalDate bookingDate;

    public VehicleBookingDayId() {
    }

    public VehicleBookingDayId(Long vehicleId, LocalDate bookingDate) {
        this.vehicleId = vehicleId;
        this.bookingDate = bookingDate;
    }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VehicleBookingDayId)) return false;
        VehicleBookingDayId that = (VehicleBookingDayId) o;
        return Objects.equals(vehicleId, that.vehicleId)
                && Objects.equals(bookingDate, that.bookingDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, bookingDate);
    }
}