package com.gorent.gorent.controller;

import com.gorent.gorent.dto.LoginRequest;
import com.gorent.gorent.dto.LoginResponse;
import com.gorent.gorent.dto.RegisterRequest;
import com.gorent.gorent.dto.VerifyEmailRequest;
import com.gorent.gorent.dto.VerifyOtpRequest;
import com.gorent.gorent.model.User;
import com.gorent.gorent.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP endpoints for registration, email verification, log-in and the two-factor
 * (OTP) step, backed by {@link AuthService} (SRS §3.1.1).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Register a new (unverified) account. */
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterRequest request) {
        User user = authService.register(
                request.name(), request.email(), request.password(),
                request.city(), request.street());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /** Confirm the email-verification token and activate the account. */
    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request.email(), request.token());
        return ResponseEntity.noContent().build();
    }

    /** Validate credentials and (if 2FA is on) send an OTP; returns a challenge id. */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String challengeId = authService.login(request.usernameOrEmail(), request.password());
        return ResponseEntity.ok(new LoginResponse(challengeId));
    }

    /** Complete two-factor log-in by verifying the one-time passcode. */
    @PostMapping("/verify-otp")
    public ResponseEntity<Void> verifyOtp(@RequestBody VerifyOtpRequest request) {
        authService.verifyOtp(request.challengeId(), request.otp());
        return ResponseEntity.noContent().build();
    }

    /** End the given user's session. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Long userId) {
        authService.logout(userId);
        return ResponseEntity.noContent().build();
    }
}
