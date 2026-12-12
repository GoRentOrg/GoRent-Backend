package com.gorent.gorent.DTOs;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class UniqueNamesValidator
        implements ConstraintValidator<UniqueNames, Collection<? extends Named>> {

    @Override
    public boolean isValid(Collection<? extends Named> items, ConstraintValidatorContext context) {
        if (items == null) {
            return true; // use @NotNull separately if null is not allowed
        }
        Set<String> seen = new HashSet<>();
        for (Named item : items) {
            if (item == null || item.name() == null) {
                continue; // @NotBlank on the element handles this
            }
            String key = item.name().strip().toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                return false;
            }
        }
        return true;
    }
}