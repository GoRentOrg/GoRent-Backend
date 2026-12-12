package com.gorent.gorent.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class VehicleAttributeDTO implements Named {
    @NotBlank(message = "Name is required")
    @jakarta.validation.constraints.Size(max = 50, message = "Attribute name must be at most 50 characters")
    private String name;

    @Pattern (regexp = "(?s).*\\S.*", message = "Value text must not be blank")
    @jakarta.validation.constraints.Size(max = 100, message = "Attribute value must be at most 100 characters")
    private String valueText;

    @Digits(integer = 10, fraction = 2, message = "Value Number up to 10 digits and 2 decimal places")
    private BigDecimal valueNumber;

    @Pattern(regexp = "(?s).*\\S.*", message = "Unit must not be blank")
    @jakarta.validation.constraints.Size(max = 20, message = "Unit must be at most 20 characters")
    private String unit;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "Each attribute needs a value")
    public boolean isValueProvided() { return valueText != null || valueNumber != null; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getValueText() { return valueText; }
    public void setValueText(String valueText) { this.valueText = valueText; }
    public BigDecimal getValueNumber() { return valueNumber; }
    public void setValueNumber(BigDecimal valueNumber) { this.valueNumber = valueNumber; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    @Override
    public String name() {
        return this.name;
    }
}
