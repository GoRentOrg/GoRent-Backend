package com.gorent.gorent.dto;

/**
 * Request body for confirming the email-verification token sent at registration
 * (SRS §3.1.1.1).
 *
 * @param email the account's email
 * @param token the verification token delivered by email
 */
public record VerifyEmailRequest(String email, String token) {
}
