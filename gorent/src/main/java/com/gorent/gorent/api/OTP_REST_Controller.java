package com.gorent.gorent.api;

import com.gorent.gorent.dto.VerifyCodeRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Log-in one-time passcode (OTP) REST API — two-factor authentication
 * (SRS §3.1.1.2 steps 3–4; contract §7.3 "Log-in").
 *
 * <p>Step 2 of logging in, used only when {@code POST /api/login} (see {@code Login_REST_Controller})
 * returned {@code "twoFactorRequired": true}. Per the SRS, OTP covers the log-in step only;
 * the registration code is handled by {@code Register_REST_Controller}.</p>
 *
 * <p><b>NEEDS SERVICE — every endpoint.</b> Checking the code, starting the session and
 * sending a new code belong to the service and security layers (task #51, team leader).
 * Until they exist, each endpoint returns a fixed SAMPLE response in the contract's shape.</p>
 */
@RestController
@RequestMapping("/api/login")
public class OTP_REST_Controller {

    /** Verify the emailed OTP; the user is then logged in. Contract: {@code 204 No Content}. */
    @PostMapping("/verify")
    public ResponseEntity<Void> verify(@Valid @RequestBody VerifyCodeRequest request) {
        return ResponseEntity.noContent().build(); // SAMPLE
    }

    /** Send a new OTP. Contract: {@code 204 No Content}. */
    @PostMapping("/resend-code")
    public ResponseEntity<Void> resendCode() {
        return ResponseEntity.noContent().build(); // SAMPLE
    }
}
