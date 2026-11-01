package com.gorent.gorent.dto;

/**
 * Request body to complete two-factor log-in with a one-time passcode
 * (SRS §3.1.1.2).
 *
 * @param challengeId the id returned by the login step
 * @param otp         the code received by email
 */
public record VerifyOtpRequest(String challengeId, String otp) {
}
