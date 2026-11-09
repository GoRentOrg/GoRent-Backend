package com.gorent.gorent.dto;

/**
 * Body of the code-verification endpoints — {@code {"code": "048213"}} (contract §7.3
 * "Verification codes").
 *
 * <p>Used by {@code POST /api/register/verify}, {@code POST /api/login/verify} and,
 * later, {@code POST /api/account/verify-email}.</p>
 *
 * <p>The code is a {@link String}, not a number, so leading zeros are kept
 * ({@code "048213"}, not {@code 48213}).</p>
 *
 * <p>Validation rule (exactly 6 digits) is added in a later step.</p>
 */
public record VerifyCodeRequest(String code) {
}
