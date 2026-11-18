package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_requests")
public class ReturnRequest {

    public enum ReturnRequestType {
        ON_TIME, EARLY, EXTENSION
    }

    public enum ReturnRequestStatus {
        PENDING, DELAYED, CONFIRMED, RETURNED, CANCELLED, EXPIRED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_request_id")
    private Long returnRequestId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_id", nullable = false)
    private Rental rental;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private ReturnRequestType requestType;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false, length = 20)
    private ReturnRequestStatus requestStatus = ReturnRequestStatus.PENDING;

    @Column(name = "pickup_address", length = 255)
    private String pickupAddress;

    @Column(name = "proposed_return_date")
    private LocalDate proposedReturnDate;

    @Column(name = "extension_end")
    private LocalDate extensionEnd;

    @Column(name = "extra_cost", precision = 12, scale = 2)
    private BigDecimal extraCost;

    @Column(name = "early_return_fee", precision = 12, scale = 2)
    private BigDecimal earlyReturnFee;

    @Column(name = "renter_confirm_at")
    private LocalDateTime renterConfirmAt;

    @Column(name = "owner_confirm_at")
    private LocalDateTime ownerConfirmAt;

    public ReturnRequest() {
    }

    public Long getReturnRequestId() { return returnRequestId; }
    public void setReturnRequestId(Long returnRequestId) { this.returnRequestId = returnRequestId; }

    public Rental getRental() { return rental; }
    public void setRental(Rental rental) { this.rental = rental; }

    public ReturnRequestType getRequestType() { return requestType; }
    public void setRequestType(ReturnRequestType requestType) { this.requestType = requestType; }

    public ReturnRequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(ReturnRequestStatus requestStatus) { this.requestStatus = requestStatus; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public LocalDate getProposedReturnDate() { return proposedReturnDate; }
    public void setProposedReturnDate(LocalDate proposedReturnDate) { this.proposedReturnDate = proposedReturnDate; }

    public LocalDate getExtensionEnd() { return extensionEnd; }
    public void setExtensionEnd(LocalDate extensionEnd) { this.extensionEnd = extensionEnd; }

    public BigDecimal getExtraCost() { return extraCost; }
    public void setExtraCost(BigDecimal extraCost) { this.extraCost = extraCost; }

    public BigDecimal getEarlyReturnFee() { return earlyReturnFee; }
    public void setEarlyReturnFee(BigDecimal earlyReturnFee) { this.earlyReturnFee = earlyReturnFee; }

    public LocalDateTime getRenterConfirmAt() { return renterConfirmAt; }
    public void setRenterConfirmAt(LocalDateTime renterConfirmAt) { this.renterConfirmAt = renterConfirmAt; }

    public LocalDateTime getOwnerConfirmAt() { return ownerConfirmAt; }
    public void setOwnerConfirmAt(LocalDateTime ownerConfirmAt) { this.ownerConfirmAt = ownerConfirmAt; }
}