package com.gorent.gorent.DTOs;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ExistingVehicleCategoryValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistingVehicleCategory {

    String message() default "Vehicle category does not exist";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}