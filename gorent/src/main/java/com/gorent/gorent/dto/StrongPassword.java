package com.gorent.gorent.dto;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.OverridesAttribute;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

/**
 * Password strength rule for registration (SRS §3.1.1.1; contract §7.3).
 *
 * <p>The password must contain a digit, a lowercase letter, an uppercase letter and a special
 * character, and only printable ASCII characters — no spaces, tabs, newlines or non-ASCII
 * characters. The minimum length (8) is checked separately with {@code @Size}, so a short
 * password is reported as {@code TOO_SHORT} and a weak one as {@code TOO_WEAK} (contract §8).</p>
 *
 * <p>A dedicated annotation (rather than a plain {@code @Pattern}) lets the error handler report
 * this rule as {@code TOO_WEAK} without depending on field names.</p>
 *
 * <p>{@code null} is valid here; "required" is checked by {@code @NotBlank}.</p>
 */
@Documented
@Constraint(validatedBy = {})
@Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9])[\\x21-\\x7E]*$")
@ReportAsSingleViolation
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {

    @OverridesAttribute(constraint = Pattern.class, name = "message")
    String message() default "Password must contain a digit, a lowercase letter, an uppercase letter "
            + "and a special character, with no spaces or non-ASCII characters.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
