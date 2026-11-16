package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    public enum VehicleStatus {
        NOT_RENTABLE, RENTABLE, RENTED
    }

    public enum RegistrationStatus {
        PENDING, VERIFIED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Long vehicleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserAccount owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private VehicleCategory category;

    @Column(name = "make", length = 80, nullable = false)
    private String make;

    @Column(name = "model", length = 80, nullable = false)
    private String model;

    @Column(name = "ownership_year", nullable = false)
    private Integer ownershipYear;

    @Column(name = "vin", length = 17, nullable = false, unique = true)
    private String vin;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false, length = 20)
    private RegistrationStatus registrationStatus = RegistrationStatus.PENDING;

    @Column(name = "base_daily_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseDailyPrice;

    @Column(name = "location_city", length = 100, nullable = false)
    private String locationCity;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_status", nullable = false, length = 20)
    private VehicleStatus vehicleStatus = VehicleStatus.NOT_RENTABLE;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleAvailabilityBlock> availabilityBlocks = new ArrayList<>();

    public Vehicle() {
    }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public UserAccount getOwner() { return owner; }
    public void setOwner(UserAccount owner) { this.owner = owner; }

    public VehicleCategory getCategory() { return category; }
    public void setCategory(VehicleCategory category) { this.category = category; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getOwnershipYear() { return ownershipYear; }
    public void setOwnershipYear(Integer ownershipYear) { this.ownershipYear = ownershipYear; }

    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }

    public RegistrationStatus getRegistrationStatus() { return registrationStatus; }
    public void setRegistrationStatus(RegistrationStatus registrationStatus) { this.registrationStatus = registrationStatus; }

    public BigDecimal getBaseDailyPrice() { return baseDailyPrice; }
    public void setBaseDailyPrice(BigDecimal baseDailyPrice) { this.baseDailyPrice = baseDailyPrice; }

    public String getLocationCity() { return locationCity; }
    public void setLocationCity(String locationCity) { this.locationCity = locationCity; }

    public VehicleStatus getVehicleStatus() { return vehicleStatus; }
    public void setVehicleStatus(VehicleStatus vehicleStatus) { this.vehicleStatus = vehicleStatus; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<VehicleImage> getImages() { return images; }
    public void setImages(List<VehicleImage> images) { this.images = images; }

    public List<VehicleAttribute> getAttributes() { return attributes; }
    public void setAttributes(List<VehicleAttribute> attributes) { this.attributes = attributes; }

    public List<VehicleAvailabilityBlock> getAvailabilityBlocks() { return availabilityBlocks; }
    public void setAvailabilityBlocks(List<VehicleAvailabilityBlock> availabilityBlocks) { this.availabilityBlocks = availabilityBlocks; }
}