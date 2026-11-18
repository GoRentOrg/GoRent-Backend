package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rentals")
public class Rental {

    public enum RentalStatus {
        CONFIRMED, ACTIVE, RETURN_PENDING, COMPLETED, CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_id")
    private Long rentalId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private RentRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renter_id", nullable = false)
    private UserAccount renter;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "agreed_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal agreedCost;

    @Column(name = "pickup_address", length = 255, nullable = false)
    private String pickupAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "rental_status", nullable = false, length = 20)
    private RentalStatus rentalStatus = RentalStatus.CONFIRMED;

    @OneToMany(mappedBy = "rental")
    private List<VehicleBookingDay> bookingDays = new ArrayList<>();

    public Rental() {
    }

    public Long getRentalId() { return rentalId; }
    public void setRentalId(Long rentalId) { this.rentalId = rentalId; }

    public RentRequest getRequest() { return request; }
    public void setRequest(RentRequest request) { this.request = request; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public UserAccount getRenter() { return renter; }
    public void setRenter(UserAccount renter) { this.renter = renter; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getAgreedCost() { return agreedCost; }
    public void setAgreedCost(BigDecimal agreedCost) { this.agreedCost = agreedCost; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public RentalStatus getRentalStatus() { return rentalStatus; }
    public void setRentalStatus(RentalStatus rentalStatus) { this.rentalStatus = rentalStatus; }

    public List<VehicleBookingDay> getBookingDays() { return bookingDays; }
    public void setBookingDays(List<VehicleBookingDay> bookingDays) { this.bookingDays = bookingDays; }
}