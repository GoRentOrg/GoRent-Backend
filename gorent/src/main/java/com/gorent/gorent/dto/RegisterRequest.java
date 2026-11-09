package com.gorent.gorent.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
 * <p>The annotations are the contract's field rules (§7.3 "Registration" table). An invalid
 * request gets {@code 400 VALIDATION_FAILED} with one entry per broken rule (§8).</p>
 *
 * <p>Not checked here — they need server logic or the database (task #51): the nickname's
 * inappropriate-words check, "Saudi Arabia only" for the address, and whether the username or
 * email is already taken ({@code 409}).</p>
 *
 * <p>Consent flags are {@link Boolean} (not {@code boolean}) so a missing value arrives as
 * {@code null} and is reported as required, instead of silently becoming {@code false}.</p>
 */
public record RegisterRequest(

        @NotBlank(message = "Username is required.")
        @Size(min = 3, max = 20, message = "Username must be 3 to 20 characters.")
        @Pattern(regexp = "^[a-z0-9_]*$",
                message = "Username may contain only lowercase letters, digits and underscores.")
        String username,

        @NotBlank(message = "Nickname is required.")
        @Size(min = 3, max = 30, message = "Nickname must be 3 to 30 characters.")
        String nickname,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email must be a valid address, e.g. user@example.com.")
        String email,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, message = "Password must be at least 8 characters.")
        @StrongPassword
        String password,

        @NotNull(message = "Address is required.")
        @Valid
        AddressDto address,

        @NotNull(message = "You must accept the terms of service.")
        @AssertTrue(message = "You must accept the terms of service.")
        Boolean termsAccepted,

        @NotNull(message = "You must accept the privacy policy.")
        @AssertTrue(message = "You must accept the privacy policy.")
        Boolean privacyPolicyAccepted) {
}
