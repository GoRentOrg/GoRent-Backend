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

    // ONE terms row per request (uq_rental_terms_request)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private RentRequest request;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "agreed_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal agreedCost;

    @Column(name = "lat", nullable = false, precision = 9, scale = 6)
    private BigDecimal pickupLat;

    @Column(name = "lon", nullable = false, precision = 9, scale = 6)
    private BigDecimal pickupLon;

    @Column(name = "maintenance_terms", columnDefinition = "TEXT")
    private String maintenanceTerms;

    @Column(name = "owner_accept_at")
    private LocalDateTime ownerAcceptAt;

    @Column(name = "renter_accept_at")
    private LocalDateTime renterAcceptAt;

    public RentalTerms(RentRequest request, LocalDate startDate, LocalDate endDate, BigDecimal agreedCost,
            BigDecimal pickupLat, BigDecimal pickupLon) {
        this.request = request;
        this.startDate = startDate;
        this.endDate = endDate;
        this.agreedCost = agreedCost;
        this.pickupLat = pickupLat;
        this.pickupLon = pickupLon;
    }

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

    public BigDecimal getPickupLat() { return pickupLat; }
    public void setPickupLat(BigDecimal pickupLat) { this.pickupLat = pickupLat; }

    public BigDecimal getPickupLon() { return pickupLon; }
    public void setPickupLon(BigDecimal pickupLon) { this.pickupLon = pickupLon; }

    public String getMaintenanceTerms() { return maintenanceTerms; }
    public void setMaintenanceTerms(String maintenanceTerms) { this.maintenanceTerms = maintenanceTerms; }

    public LocalDateTime getOwnerAcceptAt() { return ownerAcceptAt; }
    public void setOwnerAcceptAt(LocalDateTime ownerAcceptAt) { this.ownerAcceptAt = ownerAcceptAt; }

    public LocalDateTime getRenterAcceptAt() { return renterAcceptAt; }
    public void setRenterAcceptAt(LocalDateTime renterAcceptAt) { this.renterAcceptAt = renterAcceptAt; }
}