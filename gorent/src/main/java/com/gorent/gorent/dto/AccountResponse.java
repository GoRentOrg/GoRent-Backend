package com.gorent.gorent.dto;

import java.time.Instant;

/**
 * The logged-in user's own account (SRS §3.1.2.1; contract §7.2).
 *
 * <p>Returned by {@code POST /api/register/verify}, and later by {@code GET} and
 * {@code PATCH /api/account}.</p>
 *
 * <pre>
 * { "id": 7, "username": "saad", "email": "saad@example.com", "nickname": "Saad",
 *   "phone": null, "address": { "city": "Riyadh", "street": "King Fahd Rd" },
 *   "createdAt": "2026-11-02T09:15:00Z" }
 * </pre>
 *
 * <p>{@code phone} is {@code null} when the user has not added one (contract §6: null = no
 * value yet). The password and server-internal fields (password hash, OTP data, failed-login
 * count, lock time, account status) are never part of this response (contract §7.2).</p>
 */
public record AccountResponse(
        long id,
        String username,
        String email,
        String nickname,
        String phone,
        AddressDto address,
        Instant createdAt) {
}
