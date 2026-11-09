package com.gorent.gorent.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Body of {@code POST /api/login} — log-in credentials (SRS §3.1.1.2; contract §7.3 "Log-in").
 *
 * <pre>{ "usernameOrEmail": "saad", "password": "My#Pass1", "rememberMe": false }</pre>
 *
 * <p>Only "required" is checked. The registration format rules are deliberately <b>not</b>
 * applied at log-in: a password that breaks them is simply a wrong password, reported as the
 * generic {@code 401 INVALID_CREDENTIALS} (contract §8) — a format error would reveal the
 * rules, and users would be locked out if the rules ever change. See the contract §7.3
 * deviations.</p>
 *
 * <p>{@code rememberMe} is optional: {@code null} (left out) is treated as {@code false} —
 * the session expires after 15 minutes of inactivity, or after 7 days when {@code true}
 * (SRS §5.2).</p>
 */
public record LoginRequest(

        @NotBlank(message = "Username or email is required.")
        String usernameOrEmail,

        @NotBlank(message = "Password is required.")
        String password,

        Boolean rememberMe) {
}
