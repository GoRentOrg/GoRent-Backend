package com.gorent.gorent.dto;

/**
 * Response to a successful first log-in step. The caller uses the challenge id to
 * complete the two-factor (OTP) step (SRS §3.1.1.2).
 *
 * @param challengeId opaque id carried into OTP verification
 */
public record LoginResponse(String challengeId) {
}
