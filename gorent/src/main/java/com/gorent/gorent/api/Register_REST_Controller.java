package com.gorent.gorent.api;

import java.net.URI;
import java.time.Instant;

import com.gorent.gorent.dto.AccountResponse;
import com.gorent.gorent.dto.AddressDto;
import com.gorent.gorent.dto.RegisterCompleteRequest;
import com.gorent.gorent.dto.RegisterRequest;
import com.gorent.gorent.dto.VerifyCodeRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Registration REST API (SRS §3.1.1.1; contract §7.3 "Registration").
 *
 * <p>Registration is identity-first (SDD DD-6, 6.5.2) and takes three calls: the username and
 * email are sent first and a code is emailed; the code is verified; then the remaining details
 * are sent and the account is created. No account exists until the last call
 * (SRS §3.1.1.1 steps 5–6).</p>
 *
 * <p><b>NEEDS SERVICE — every endpoint.</b> Checking that the username and email are free,
 * holding the pending registration in the session, sending and checking the email code and
 * creating the account belong to the service layer (task #51; AuthService
 * {@code registrationStart}, {@code authOTP}, {@code registrationEnd}).
 * Until it exists, each endpoint returns a fixed SAMPLE response in the contract's shape,
 * so the frontend can build against it.</p>
 */
@RestController
@RequestMapping("/api/register")
public class Register_REST_Controller {

    /**
     * Step 1 — start with the username and email; a code is emailed.
     * Contract: {@code 202 Accepted}, no body; {@code 409 ALREADY_EXISTS} if either is taken.
     */
    @PostMapping
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.accepted().build(); // SAMPLE
    }

    /** Step 2 — verify the emailed code. No account exists yet. Contract: {@code 204 No Content}. */
    @PostMapping("/verify")
    public ResponseEntity<Void> verify(@Valid @RequestBody VerifyCodeRequest request) {
        return ResponseEntity.noContent().build(); // SAMPLE
    }

    /**
     * Step 3 — send the remaining details; the account is created and the user logged in.
     * Contract: {@code 201 Created} with the account and {@code Location: /api/account};
     * {@code 409 INVALID_STATE} if the email is not verified yet.
     */
    @PostMapping("/complete")
    public ResponseEntity<AccountResponse> complete(@Valid @RequestBody RegisterCompleteRequest request) {
        return ResponseEntity.created(URI.create("/api/account")).body(SAMPLE_ACCOUNT); // SAMPLE
    }

    /** Cancel the pending registration. Contract: {@code 204 No Content}. */
    @PostMapping("/cancel")
    public ResponseEntity<Void> cancel() {
        return ResponseEntity.noContent().build(); // SAMPLE
    }

    /** Send a new code. Contract: {@code 204 No Content}. */
    @PostMapping("/resend-code")
    public ResponseEntity<Void> resendCode() {
        return ResponseEntity.noContent().build(); // SAMPLE
    }

    /** SAMPLE account in the contract's shape (§7.2). Remove when the service exists. */
    private static final AccountResponse SAMPLE_ACCOUNT = new AccountResponse(
            7, "saad", "saad@example.com", "Saad", null,
            new AddressDto("Riyadh", "King Fahd Rd"),
            Instant.parse("2026-11-02T09:15:00Z"));
}
