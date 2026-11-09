package com.gorent.gorent.dto;

/**
 * Response of {@code POST /api/login} (contract §7.3 "Log-in").
 *
 * <p>{@code false} — the user is logged in. {@code true} — an OTP was emailed; finish with
 * {@code POST /api/login/verify}.</p>
 *
 * <p>Uses {@code boolean} (not {@link Boolean}): a response is always filled in by the server,
 * so the value can never be missing.</p>
 */
public record LoginResponse(boolean twoFactorRequired) {
}
