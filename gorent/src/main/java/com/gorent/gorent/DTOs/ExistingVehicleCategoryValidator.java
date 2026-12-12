package com.gorent.gorent.DTOs;

import com.gorent.gorent.configurations.VehicleCategoryConstants;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ExistingVehicleCategoryValidator
        implements ConstraintValidator<ExistingVehicleCategory, Long> {

    private final VehicleCategoryConstants categories;

    public ExistingVehicleCategoryValidator(VehicleCategoryConstants categories) {
        this.categories = categories;
    }

    @Override
    public boolean isValid(Long id, ConstraintValidatorContext context) {
        return id == null || categories.findById(id).isPresent(); // null is left to @NotNull
    }
}