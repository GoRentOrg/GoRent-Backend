package com.gorent.gorent.DTOs;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Period;

public class AgeRangeValidator implements ConstraintValidator<AgeRange, LocalDate> {

    private int min;
    private int max;

    @Override
    public void initialize(AgeRange annotation) {
        this.min = annotation.min();
        this.max = annotation.max();
    }

    @Override
    public boolean isValid(LocalDate dob, ConstraintValidatorContext context) {
        if (dob == null) {
            return true; // leave required checks to @NotNull
        }
        LocalDate today = LocalDate.now();
        if (dob.isAfter(today)) {
            return false;
        }
        int age = Period.between(dob, today).getYears();
        return age >= min && age <= max;
    }
}