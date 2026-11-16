package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental_terms")
public class RentalTerms {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "term_id")
    private Long termId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private RentRequest request;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "agreed_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal agreedCost;

    @Column(name = "pickup_address", length = 255, nullable = false)
    private String pickupAddress;

    @Column(name = "maintenance_terms", columnDefinition = "TEXT")
    private String maintenanceTerms;

    @Column(name = "owner_accept_at")
    private LocalDateTime ownerAcceptAt;

    @Column(name = "renter_accept_at")
    private LocalDateTime renterAcceptAt;

    public RentalTerms() {
    }

    public Long getTermId() { return termId; }
    public void setTermId(Long termId) { this.termId = termId; }

    public RentRequest getRequest() { return request; }
    public void setRequest(RentRequest request) { this.request = request; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getAgreedCost() { return agreedCost; }
    public void setAgreedCost(BigDecimal agreedCost) { this.agreedCost = agreedCost; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getMaintenanceTerms() { return maintenanceTerms; }
    public void setMaintenanceTerms(String maintenanceTerms) { this.maintenanceTerms = maintenanceTerms; }

    public LocalDateTime getOwnerAcceptAt() { return ownerAcceptAt; }
    public void setOwnerAcceptAt(LocalDateTime ownerAcceptAt) { this.ownerAcceptAt = ownerAcceptAt; }

    public LocalDateTime getRenterAcceptAt() { return renterAcceptAt; }
    public void setRenterAcceptAt(LocalDateTime renterAcceptAt) { this.renterAcceptAt = renterAcceptAt; }
}