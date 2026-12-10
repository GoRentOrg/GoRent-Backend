package com.gorent.gorent.DTOs;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = SaudiPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface SaudiPhone {

    String message() default "Must be a valid Saudi phone number";

    /** If true, landline numbers are rejected. */
    boolean mobileOnly() default true;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}