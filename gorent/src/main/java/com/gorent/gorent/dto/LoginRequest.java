package com.gorent.gorent.dto;

/**
 * Body of {@code POST /api/login} — log-in credentials (SRS §3.1.1.2; contract §7.3 "Log-in").
 *
 * <pre>{ "usernameOrEmail": "saad", "password": "My#Pass1", "rememberMe": false }</pre>
 *
 * <p>{@code rememberMe} is optional: {@code null} (left out) is treated as {@code false} —
 * the session expires after 15 minutes of inactivity, or after 7 days when {@code true}
 * (SRS §5.2).</p>
 *
 * <p>Validation rules (both credentials required) are added in a later step.</p>
 */
public record LoginRequest(String usernameOrEmail, String password, Boolean rememberMe) {
}
