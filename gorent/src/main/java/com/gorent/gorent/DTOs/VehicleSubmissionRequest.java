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

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Must be at most 50 characters")
    private String make;

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Must be at most 50 characters")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be 1900 or later")
    @MaxCurrentYear
    private Integer ownershipYear;

    @DecimalMin(value = "0.00", inclusive = true, message = "Must be greater than 0")
    @DecimalMax(value = "999999.99", inclusive = true, message = "Must be less than 999999.00")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal baseDailyPrice;

    @Size(max = 1024, message = "Must be at most 1024 characters")
    @Pattern (regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String description;

    @Max (10)
    @NotEmpty 
    @UniqueNames
    private List<@Valid VehicleAttributeDTO> vehicleAttributes;

    @NotEmpty 
    @Min (1)
    @Max (5)
    private List<@NotNull MultipartFile> images;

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
}
