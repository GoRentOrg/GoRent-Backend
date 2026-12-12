package com.gorent.gorent.entity;

import java.time.Instant;

public record OtpDetails(Long id, Long userId, Otp.Purpose purpose, String codeHash, Instant expiresAt, int attempts) {

}
