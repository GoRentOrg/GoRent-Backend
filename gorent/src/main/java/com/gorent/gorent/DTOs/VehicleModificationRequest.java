package com.gorent.gorent.DTOs;

import java.math.BigDecimal;

import com.gorent.gorent.entity.Vehicle.VehicleStatus;

import jakarta.validation.constraints.*;

public class VehicleModificationRequest {
    @ExistingVehicleCategory
    private Long category;

    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String make;

    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String model;
    
    @Min(value = 1900, message = "Year must be 1900 or later")
    @MaxCurrentYear
    private Integer ownershipYear;
    
    @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than 0")
    @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal baseDailyPrice;
    
    private VehicleStatus vehicleStatus;

    @Size(max = 1024, message = "Must be at most 1024 characters")
    private String description;

    public Long getCategory() {
        return category;
    }

    public void setCategory(Long category) {
        this.category = category;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getOwnershipYear() {
        return ownershipYear;
    }

    public void setOwnershipYear(Integer ownershipYear) {
        this.ownershipYear = ownershipYear;
    }

    public BigDecimal getBaseDailyPrice() {
        return baseDailyPrice;
    }

    public void setBaseDailyPrice(BigDecimal baseDailyPrice) {
        this.baseDailyPrice = baseDailyPrice;
    }

    public VehicleStatus getVehicleStatus() {
        return vehicleStatus;
    }

    public void setVehicleStatus(VehicleStatus vehicleStatus) {
        this.vehicleStatus = vehicleStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
