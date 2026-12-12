package com.gorent.gorent.DTOs;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public class VehicleSubmissionRequest {
    @NotNull
    @ExistingVehicleCategory
    private Long category;

    private Long location; // no longer used: a vehicle is shown in its owner's city

    @Size(max = 100, message = "The landmark must be at most 100 characters")
    private String landmark;

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public Long getLocation() { return location; }
    public void setLocation(Long location) { this.location = location; }

    @NotBlank(message = "Make is required")
    @Size(min = 2, max = 50, message = "Make must be 2 to 50 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)")
    private String make;

    @NotBlank(message = "Model is required")
    @Size(min = 2, max = 50, message = "Model must be 2 to 50 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1980, message = "Year must be 1980 or later")
    @MaxCurrentYear
    private Integer ownershipYear;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "20.00", inclusive = true, message = "The daily price must be at least SAR 20")
    @DecimalMax(value = "5000.00", inclusive = true, message = "The daily price must be at most SAR 5,000")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal baseDailyPrice;

    @Size(max = 1024, message = "Must be at most 1024 characters")
    @Pattern (regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String description;

    @Size(max = 10, message = "At most 10 attributes")
    @NotEmpty 
    @UniqueNames
    private List<@Valid VehicleAttributeDTO> vehicleAttributes;

    @NotEmpty 
    @Size(min = 1, max = 5, message = "Between 1 and 5 photos")
    private List<@NotNull MultipartFile> images;

    /** Whether renters can see and request the vehicle right away. Off by default. */
    private boolean available = false;

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public java.util.List<VehicleAttributeDTO> getVehicleAttributes() { return vehicleAttributes; }
    public void setVehicleAttributes(java.util.List<VehicleAttributeDTO> vehicleAttributes) { this.vehicleAttributes = vehicleAttributes; }
    public java.util.List<org.springframework.web.multipart.MultipartFile> getImages() { return images; }
    public void setImages(java.util.List<org.springframework.web.multipart.MultipartFile> images) { this.images = images; }
}
