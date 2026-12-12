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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private VehicleCategory category;

    @Column(name = "make", length = 80, nullable = false)
    private String make;

    @Column(name = "model", length = 80, nullable = false)
    private String model;

    @Column(name = "ownership_year", nullable = false)
    private Integer ownershipYear;

    @Column(name = "base_daily_price", nullable = true, precision = 12, scale = 2)
    private BigDecimal baseDailyPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_status", nullable = false, length = 20)
    private VehicleStatus vehicleStatus = VehicleStatus.NOT_RENTABLE;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleAttribute> attributes = new ArrayList<>();

    /** Where the vehicle is. Optional: older vehicles without one use their owner's street. */
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "street_id")
    private Street street;

    /** Optional free text from the owner, e.g. "near Riyadh Park". */
    @jakarta.persistence.Column(name = "landmark", length = 100)
    private String landmark;

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public Street getStreet() { return street; }
    public void setStreet(Street street) { this.street = street; }

    /** The street to use for this vehicle: its own, or else its owner's. */
    public Street effectiveStreet() { return street != null ? street : owner.getStreet(); }

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleAvailabilityBlock> availabilityBlocks = new ArrayList<>();

    public Vehicle(User owner, VehicleCategory category, String make, String model, Integer ownershipYear,
            BigDecimal baseDailyPrice, String description) {
        this.owner = owner;
        this.category = category;
        this.make = make;
        this.model = model;
        this.ownershipYear = ownershipYear;
        this.baseDailyPrice = baseDailyPrice;
        this.description = description;
    }

    public Vehicle() {
    }

    public Long getId() { return id; }
    public void setId(Long vehicleId) { this.id = vehicleId; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public VehicleCategory getCategory() { return category; }
    public void setCategory(VehicleCategory category) { this.category = category; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getOwnershipYear() { return ownershipYear; }
    public void setOwnershipYear(Integer ownershipYear) { this.ownershipYear = ownershipYear; }

    public BigDecimal getBaseDailyPrice() { return baseDailyPrice; }
    public void setBaseDailyPrice(BigDecimal baseDailyPrice) { this.baseDailyPrice = baseDailyPrice; }

    public VehicleStatus getVehicleStatus() { return vehicleStatus; }
    public void setVehicleStatus(VehicleStatus vehicleStatus) { this.vehicleStatus = vehicleStatus; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<VehicleImage> getImages() { return images; }
    public void setImages(List<VehicleImage> images) { this.images = images; }

    public List<VehicleAttribute> getAttributes() { return attributes; }
    public void setAttributes(List<VehicleAttribute> attributes) { this.attributes = attributes; }

    public List<VehicleAvailabilityBlock> getAvailabilityBlocks() { return availabilityBlocks; }
    public void setAvailabilityBlocks(List<VehicleAvailabilityBlock> b) { this.availabilityBlocks = b; }
}