package com.gorent.gorent.dto;

/**
 * Request body to begin logging in (SRS §3.1.1.2).
 *
 * @param usernameOrEmail either identifier may be used
 * @param password        plaintext password, hash-compared server-side
 */
public record LoginRequest(String usernameOrEmail, String password) {
}
