package com.gorent.gorent.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public class VehicleSearchCondition {
    @Size(max = 30, message = "Must be at most 30 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String owner;
    @ExistingVehicleCategory
    private Long category;
    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String brand;
    @Size(max = 50, message = "Must be at most 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    private String model;
    @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0")
    @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal minBaseDailyPrice;
    @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0")
    @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00")
    @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places")
    private BigDecimal maxBaseDailyPrice;
    public VehicleSearchCondition(
            @Size(max = 30, message = "Must be at most 30 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String owner,
            Long category,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String brand,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String model,
            @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0") @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal minBaseDailyPrice,
            @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0") @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal maxBaseDailyPrice) {
        this.owner = owner;
        this.category = category;
        this.brand = brand;
        this.model = model;
        this.minBaseDailyPrice = minBaseDailyPrice;
        this.maxBaseDailyPrice = maxBaseDailyPrice;
    }
    public String getOwner() {
        return owner;
    }
    public void setOwner(String owner) {
        this.owner = owner;
    }
    public Long getCategory() {
        return category;
    }
    public void setCategory(Long category) {
        this.category = category;
    }
    public String getBrand() {
        return brand;
    }
    public void setBrand(String brand) {
        this.brand = brand;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public BigDecimal getMinBaseDailyPrice() {
        return minBaseDailyPrice;
    }
    public void setMinBaseDailyPrice(BigDecimal minBaseDailyPrice) {
        this.minBaseDailyPrice = minBaseDailyPrice;
    }
    public BigDecimal getMaxBaseDailyPrice() {
        return maxBaseDailyPrice;
    }
    public void setMaxBaseDailyPrice(BigDecimal maxBaseDailyPrice) {
        this.maxBaseDailyPrice = maxBaseDailyPrice;
    }

}
