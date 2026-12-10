package com.gorent.gorent.DTOs;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class SaudiPhoneValidator implements ConstraintValidator<SaudiPhone, String> {

    private static final Pattern MOBILE = Pattern.compile("^5\\d{8}$");
    private static final Pattern LANDLINE = Pattern.compile("^1[1-467]\\d{7}$");

    private boolean mobileOnly;

    @Override
    public void initialize(SaudiPhone annotation) {
        this.mobileOnly = annotation.mobileOnly();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // use @NotBlank separately if the field is required
        }
        String national = toNational(value);
        if (MOBILE.matcher(national).matches()) {
            return true;
        }
        return !mobileOnly && LANDLINE.matcher(national).matches();
    }

    /** Strips separators, the country code and the trunk "0": returns e.g. "551234567". */
    public static String toNational(String input) {
        String s = input.replaceAll("[\\s\\-().]", "");
        if (s.startsWith("+966")) {
            s = s.substring(4);
        } else if (s.startsWith("00966")) {
            s = s.substring(5);
        } else if (s.startsWith("966")) {
            s = s.substring(3);
        }
        if (s.startsWith("0")) {
            s = s.substring(1);
        }
        return s;
    }

    /** Canonical form for storage, e.g. "+966551234567". Call only after validation. */
    public static String toE164(String input) {
        return "+966" + toNational(input);
    }
}