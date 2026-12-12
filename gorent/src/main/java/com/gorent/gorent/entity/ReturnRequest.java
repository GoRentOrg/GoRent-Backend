package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_requests")
public class ReturnRequest {

    public enum ReturnRequestType {
        ON_TIME, EARLY, LATE, EXTENSION
    }

    public enum ReturnRequestStatus {
        PENDING, DELAYED, CONFIRMED, RETURNED, CANCELLED, EXPIRED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_request_id")
    private Long returnRequestId;

    // now references the rental REQUEST, not a rentals table
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private RentRequest request;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private ReturnRequestType requestType;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false, length = 20)
    private ReturnRequestStatus requestStatus = ReturnRequestStatus.PENDING;

    @Column(name = "lat", precision = 9, scale = 6)
    private BigDecimal pickupLat;

    @Column(name = "lon", precision = 9, scale = 6)
    private BigDecimal pickupLon;

    @Column(name = "proposed_return_date")
    private LocalDate proposedReturnDate;

    @Column(name = "extension_end")
    private LocalDate extensionEnd;

    @Column(name = "extra_cost", precision = 12, scale = 2)
    private BigDecimal extraCost;

    @Column(name = "early_return_fee", precision = 12, scale = 2)
    private BigDecimal earlyReturnFee;

    // set by the owner when confirming a return: the early/late fee (0 = forgiven)
    @Column(name = "return_fee", precision = 12, scale = 2)
    private BigDecimal returnFee;

    @Column(name = "renter_confirm_at")
    private LocalDateTime renterConfirmAt;

    @Column(name = "owner_confirm_at")
    private LocalDateTime ownerConfirmAt;

    public ReturnRequest() {
    }

    public Long getReturnRequestId() { return returnRequestId; }
    public void setReturnRequestId(Long id) { this.returnRequestId = id; }

    public RentRequest getRequest() { return request; }
    public void setRequest(RentRequest request) { this.request = request; }

    public ReturnRequestType getRequestType() { return requestType; }
    public void setRequestType(ReturnRequestType t) { this.requestType = t; }

    public ReturnRequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(ReturnRequestStatus s) { this.requestStatus = s; }

    public BigDecimal getPickupLat() { return pickupLat; }
    public void setPickupLat(BigDecimal pickupLat) { this.pickupLat = pickupLat; }

    public BigDecimal getPickupLon() { return pickupLon; }
    public void setPickupLon(BigDecimal pickupLon) { this.pickupLon = pickupLon; }

    public LocalDate getProposedReturnDate() { return proposedReturnDate; }
    public void setProposedReturnDate(LocalDate d) { this.proposedReturnDate = d; }

    public LocalDate getExtensionEnd() { return extensionEnd; }
    public void setExtensionEnd(LocalDate extensionEnd) { this.extensionEnd = extensionEnd; }

    public BigDecimal getExtraCost() { return extraCost; }
    public void setExtraCost(BigDecimal extraCost) { this.extraCost = extraCost; }

    public BigDecimal getEarlyReturnFee() { return earlyReturnFee; }
    public void setEarlyReturnFee(BigDecimal earlyReturnFee) { this.earlyReturnFee = earlyReturnFee; }

    public BigDecimal getReturnFee() { return returnFee; }
    public void setReturnFee(BigDecimal returnFee) { this.returnFee = returnFee; }
    public LocalDateTime getRenterConfirmAt() { return renterConfirmAt; }
    public void setRenterConfirmAt(LocalDateTime t) { this.renterConfirmAt = t; }

    public LocalDateTime getOwnerConfirmAt() { return ownerConfirmAt; }
    public void setOwnerConfirmAt(LocalDateTime t) { this.ownerConfirmAt = t; }
}