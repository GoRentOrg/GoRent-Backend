package com.gorent.gorent.controllers.REST_API;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.OtpVerifyRequest;
import com.gorent.gorent.services.AuthService;
import com.gorent.gorent.services.SessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
public class AuthController {
    private final SessionService sessionService;
    private final AuthService authService;
    

    public AuthController(SessionService sessionService, AuthService authService) {
        this.sessionService = sessionService;
        this.authService = authService;
    }


    @PostMapping("/api/otp/verify")
    public ResponseEntity<Void> otpVerify(/*@Valid @RequestBody OtpVerifyRequest otpReq,*/Authentication auth, HttpServletRequest request,
            HttpServletResponse response) {
        sessionService.createSession(auth.getName(), "REG_VERIFIED", request, response);
        return ResponseEntity.ok().build();
    }
}
