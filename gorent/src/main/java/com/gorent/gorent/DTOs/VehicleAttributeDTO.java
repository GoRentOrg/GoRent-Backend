package com.gorent.gorent.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class VehicleAttributeDTO implements Named {
    @NotBlank(message = "Name is required")
    private String name;

    @Pattern (regexp = "(?s).*\\S.*", message = "Value text must not be blank")
    private String valueText;

    @Digits(integer = 10, fraction = 2, message = "Value Number up to 10 digits and 2 decimal places")
    private BigDecimal valueNumber;

    @Pattern(regexp = "(?s).*\\S.*", message = "Unit must not be blank")
    private String unit;

    @Override
    public String name() {
        return this.name;
    }
}
