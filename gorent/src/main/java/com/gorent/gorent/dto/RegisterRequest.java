package com.gorent.gorent.dto;

/**
 * Body of {@code POST /api/register} — registration details (SRS §3.1.1.1; contract §7.3).
 *
 * <pre>
 * {
 *   "username": "saad",
 *   "nickname": "Saad",
 *   "email": "saad@example.com",
 *   "password": "My#Pass1",
 *   "address": { "city": "Riyadh", "street": "King Fahd Rd" },
 *   "termsAccepted": true,
 *   "privacyPolicyAccepted": true
 * }
 * </pre>
 *
 * <p>Consent flags are {@link Boolean} (not {@code boolean}) so a missing value arrives as
 * {@code null} and can be reported as required, instead of silently becoming {@code false}.</p>
 *
 * <p>Validation rules (contract §7.3 "Registration" table) are added in a later step.</p>
 */
public record RegisterRequest(
        String username,
        String nickname,
        String email,
        String password,
        AddressDto address,
        Boolean termsAccepted,
        Boolean privacyPolicyAccepted) {
}
