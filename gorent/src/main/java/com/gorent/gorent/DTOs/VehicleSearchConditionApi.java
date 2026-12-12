package com.gorent.gorent.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public class VehicleSearchConditionApi extends VehicleSearchCondition {
    @Positive 
    private Integer page = 1;
    public VehicleSearchConditionApi(@Positive Integer page,
            @Size(max = 30, message = "Must be at most 30 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String owner,
            Long category,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String brand,
            @Size(max = 50, message = "Must be at most 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank") String model,
            @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0") @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal minBaseDailyPrice,
            @DecimalMin(value = "0.00", inclusive = false, message = "Must be greater than or equal 0") @DecimalMax(value = "999999.00", inclusive = true, message = "Must be less than 999999.00") @Digits(integer = 6, fraction = 2, message = "Up to 6 digits and 2 decimal places") BigDecimal maxBaseDailyPrice) {
        super(owner,category, brand, model, minBaseDailyPrice, maxBaseDailyPrice);
        this.page = page;
    }
    public Integer getPage() {
        return page;
    }
    public void setPage(Integer page) {
        this.page = page;
    }
}
