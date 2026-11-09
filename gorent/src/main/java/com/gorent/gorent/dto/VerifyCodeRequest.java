package com.gorent.gorent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Body of the code-verification endpoints — {@code {"code": "048213"}} (contract §7.3
 * "Verification codes").
 *
 * <p>Used by {@code POST /api/register/verify}, {@code POST /api/login/verify} and,
 * later, {@code POST /api/account/verify-email}.</p>
 *
 * <p>The code is a {@link String}, not a number, so leading zeros are kept
 * ({@code "048213"}, not {@code 48213}). It must be exactly 6 digits. Whether the code is
 * correct or expired is checked by the service layer (task #51).</p>
 */
public record VerifyCodeRequest(

        @NotBlank(message = "Code is required.")
        @Pattern(regexp = "^[0-9]{6}$", message = "Code must be exactly 6 digits.")
        String code) {
}
