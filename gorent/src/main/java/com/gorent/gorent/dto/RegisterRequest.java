package com.gorent.gorent.dto;

/**
 * Request body for registering a new account (SRS §3.1.1.1).
 *
 * @param name     desired display name
 * @param email    unique email address
 * @param password plaintext password (hashed server-side; never stored raw)
 * @param city     city within Saudi Arabia
 * @param street   street within the city
 */
public record RegisterRequest(
        String name,
        String email,
        String password,
        String city,
        String street
) {
}
