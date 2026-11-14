package com.gorent.gorent.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /api/register} — step 1 of identity-first registration
 * (SRS §3.1.1.1; SDD DD-6; contract §7.3).
 *
 * <pre>{ "username": "saad", "email": "saad@example.com" }</pre>
 *
 * <p>Only the identity is sent first: a code is emailed, and the remaining details follow in
 * {@link RegisterCompleteRequest} after the email is verified. No password or address is sent
 * before the email is proven.</p>
 *
 * <p>The annotations are the contract's field rules (§7.3 "Registration" table). An invalid
 * request gets {@code 400 VALIDATION_FAILED} with one entry per broken rule (§8). Whether the
 * username or email is already taken ({@code 409}) needs the database (task #51).</p>
 */
public record RegisterRequest(

        @NotBlank(message = "Username is required.")
        @Size(min = 3, max = 20, message = "Username must be 3 to 20 characters.")
        @Pattern(regexp = "^[a-z0-9_]*$",
                message = "Username may contain only lowercase letters, digits and underscores.")
        String username,

        @NotBlank(message = "Email is required.")
        @Email(message = "Email must be a valid address, e.g. user@example.com.")
        String email) {
}
