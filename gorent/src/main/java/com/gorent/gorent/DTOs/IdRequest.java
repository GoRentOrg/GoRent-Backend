package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.NotNull;

/** A request body that names one record, e.g. {"id": 5}. */
public class IdRequest {
    @NotNull
    private Long id;
    private java.math.BigDecimal pickupLat;
    private java.math.BigDecimal pickupLon;

    @jakarta.validation.constraints.Size(max = 300)
    private String reason;

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    private java.math.BigDecimal fee;
    private java.time.LocalDate newEndDate;

    public java.math.BigDecimal getFee() { return fee; }
    public void setFee(java.math.BigDecimal fee) { this.fee = fee; }
    public java.time.LocalDate getNewEndDate() { return newEndDate; }
    public void setNewEndDate(java.time.LocalDate newEndDate) { this.newEndDate = newEndDate; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public java.math.BigDecimal getPickupLat() { return pickupLat; }
    public void setPickupLat(java.math.BigDecimal pickupLat) { this.pickupLat = pickupLat; }
    public java.math.BigDecimal getPickupLon() { return pickupLon; }
    public void setPickupLon(java.math.BigDecimal pickupLon) { this.pickupLon = pickupLon; }
}
