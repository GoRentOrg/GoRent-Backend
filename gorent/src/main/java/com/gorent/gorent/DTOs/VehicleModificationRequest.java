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
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String make;

    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String model;
    
    @Min(value = 1900, message = "Year must be 1900 or later")
    @MaxCurrentYear
    private Integer ownershipYear;
    
    @DecimalMin(value = "0.00", inclusive = true, message = "Must be greater than 0")
    @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal baseDailyPrice;

    @Size(max = 1024, message = "Must be at most 1024 characters")
    private String description;

    private List<@NotNull(message = "Remove ID must not be null") Long> remove;

    private List<@NotNull(message = "Add item must not be null") @Valid VehicleAttributeDTO> add;

    public VehicleModificationRequest(
            @NotNull(message = "id cannot be empty") @PositiveOrZero(message = "id must not be negative") Long id,
            Long category,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String make,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String model,
            @Min(value = 1900, message = "Year must be 1900 or later") Integer ownershipYear,
            @DecimalMin(value = "0.00", inclusive = true, message = "Must be greater than 0") @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal baseDailyPrice,
            @Size(max = 1024, message = "Must be at most 1024 characters") String description,
            List<@NotNull(message = "Remove ID must not be null") Long> remove,
            List<@NotNull(message = "Add item must not be null") @Valid VehicleAttributeDTO> add) {
        this.id = id;
        this.category = category;
        this.make = make;
        this.model = model;
        this.ownershipYear = ownershipYear;
        this.baseDailyPrice = baseDailyPrice;
        this.description = description;
        this.remove = remove;
        this.add = add;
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
