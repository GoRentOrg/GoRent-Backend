package com.gorent.gorent.DTOs;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class VehicleModificationRequest {
    @NotNull (message = "id cannot be empty")
    @PositiveOrZero (message = "id must not be negative")
    private Long id;
    
    @ExistingVehicleCategory
    private Long category;

    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)")
    private String make;

    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)")
    private String model;
    
    @Min(value = 1980, message = "Year must be 1980 or later")
    @MaxCurrentYear
    private Integer ownershipYear;
    
    @DecimalMin(value = "20.00", inclusive = true, message = "The daily price must be at least SAR 20")
    @DecimalMax(value = "5000.00", inclusive = true, message = "The daily price must be at most SAR 5,000")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal baseDailyPrice;

    @Size(max = 1024, message = "Must be at most 1024 characters")
    private String description;

    private Long location;

    @Size(max = 100, message = "The landmark must be at most 100 characters")
    private String landmark;

    private List<@NotNull(message = "Remove ID must not be null") Long> remove;

    private List<@NotNull(message = "Add item must not be null") @Valid VehicleAttributeDTO> add;

    public VehicleModificationRequest(
            @NotNull(message = "id cannot be empty") @PositiveOrZero(message = "id must not be negative") Long id,
            Long category,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)") String make,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "^(?=.*\\p{L})(?!.*(.)\\1{3,})[\\p{L}\\p{N}][\\p{L}\\p{N} .+/\\-]{1,49}$", message = "Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters)") String model,
            @Min(value = 1980, message = "Year must be 1980 or later") Integer ownershipYear,
            @DecimalMin(value = "20.00", inclusive = true, message = "The daily price must be at least SAR 20") @DecimalMax(value = "5000.00", inclusive = true, message = "The daily price must be at most SAR 5,000") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal baseDailyPrice,
            @Size(max = 1024, message = "Must be at most 1024 characters") String description,
            Long location,
            @Size(max = 100, message = "The landmark must be at most 100 characters") String landmark,
            List<@NotNull(message = "Remove ID must not be null") Long> remove,
            List<@NotNull(message = "Add item must not be null") @Valid VehicleAttributeDTO> add) {
        this.id = id;
        this.category = category;
        this.make = make;
        this.model = model;
        this.ownershipYear = ownershipYear;
        this.baseDailyPrice = baseDailyPrice;
        this.description = description;
        this.location = location;
        this.landmark = landmark;
        this.remove = remove;
        this.add = add;
    }

    public String getLandmark() {
        return landmark;
    }

    public Long getLocation() {
        return location;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public List<Long> getRemove() {
        return remove;
    }

    public void setRemove(List<Long> remove) {
        this.remove = remove;
    }

    public List<VehicleAttributeDTO> getAdd() {
        return add;
    }

    public void setAdd(List<VehicleAttributeDTO> add) {
        this.add = add;
    }

}
