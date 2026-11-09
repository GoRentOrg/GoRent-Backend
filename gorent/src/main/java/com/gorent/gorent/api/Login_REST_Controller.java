package com.gorent.gorent.api;

import com.gorent.gorent.dto.LoginRequest;
import com.gorent.gorent.dto.LoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Log-in REST API (SRS §3.1.1.2; contract §7.3 "Log-in").
 *
 * <p>Step 1 of logging in: check the username/email and password. If two-factor
 * authentication is on, an OTP is emailed and step 2 happens in {@code OTP_REST_Controller}
 * ({@code POST /api/login/verify}).</p>
 *
 * <p><b>NEEDS SERVICE — every endpoint.</b> Checking credentials, starting the session and
 * sending the OTP belong to the service and security layers (task #51, team leader).
 * Until they exist, each endpoint returns a fixed SAMPLE response in the contract's shape.</p>
 *
 * <p><b>Planned:</b> {@code POST /api/logout} (ends the session) will be added once
 * sessions exist — team leader's security work.</p>
 */
@RestController
@RequestMapping("/api/login")
public class Login_REST_Controller {

    /**
     * Check credentials. Contract: {@code 200} with {@code {"twoFactorRequired": true|false}} —
     * {@code false} means logged in; {@code true} means an OTP was emailed.
     */
    @PostMapping
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(new LoginResponse(true)); // SAMPLE
    }
}
