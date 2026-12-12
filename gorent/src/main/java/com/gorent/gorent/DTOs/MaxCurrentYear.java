package com.gorent.gorent.DTOs;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MaxCurrentYearValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxCurrentYear {

    String message() default "Year must not be later than the current year";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}