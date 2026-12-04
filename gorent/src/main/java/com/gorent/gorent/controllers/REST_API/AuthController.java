package com.gorent.gorent.controllers.REST_API;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.OtpVerifyRequest;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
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

    private boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    @PostMapping("/api/otp/verify")
    public ResponseEntity<Void> otpVerify(@Valid @RequestBody OtpVerifyRequest otpReq, Authentication auth,
            HttpServletRequest request,
            HttpServletResponse response) {

        var session = request.getSession(false);
        Long otpID;

        if (session.getAttribute("OTP_ID") instanceof Long t)
            otpID = t;
        else
            throw new IllegalStateException("OTP_ID not exists");

        Otp.Purpose purpose = authService.validateOTP(otpID, auth.getName(), otpReq.getOtp());

        if (purpose == null)
            throw new ResourceNotFoundException("OTP");

        if (hasRole("LOGIN_STARTED") && purpose.compareTo(Otp.Purpose.LOGIN) == 0) {
            sessionService.createSession(auth.getName(), request, response, "USER");
        } else if (hasRole("REG_STARTED") && purpose.compareTo(Otp.Purpose.SIGNUP) == 0) {
            sessionService.createSession(auth.getName(), request, response, "REG_VERIFIED");
        } else {
            throw new IllegalStateException("Purpose not registered");
        }
        session = request.getSession(false);
        session.removeAttribute("OTP_ID");
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/otp/regenerate")
    public ResponseEntity<Void> otpRegenerate(Authentication auth, HttpServletRequest request) {
        
        var session = request.getSession(false);
        Long otpID = session.getAttribute("OTP_ID") instanceof Long l? l : null;
        
        if (otpID == null)
            throw new IllegalStateException("OTP_ID must be defined");

        authService.regenerateOtp(otpID, auth.getName());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
