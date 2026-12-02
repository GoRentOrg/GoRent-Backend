package com.gorent.gorent.controllers.REST_API;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.LoginRequest;
import com.gorent.gorent.DTOs.RegisterRequest;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.services.AuthService;
import com.gorent.gorent.services.SessionService;
import com.gorent.gorent.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final UserService userService;
    private final SessionService sessionService;
    private final AuthService authService;

    public AccountController(UserService userService, SessionService sessionService, AuthService authService) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @PostMapping("/register/start")
    public ResponseEntity<Void> registerStart(@RequestBody @Valid RegisterRequest reg_req, HttpServletRequest request,
            HttpServletResponse response) {
        long tempUserID = userService.registerStart(reg_req.getUsername(), reg_req.getEmail());
        
        sessionService.createSession(String.valueOf(tempUserID), "REG_STARTED", request, response);
        
        Long otpId = authService.sendOTPToEmail(reg_req.getUsername(), reg_req.getEmail(), Otp.Purpose.SIGNUP);

        request.getSession(false).setAttribute("OTP_ID", otpId);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/register/finish")
    public ResponseEntity<Void> registerFinish(@Valid @RequestBody FinishRegistrationRequest finRegReq,
            Authentication auth, HttpServletRequest request,
            HttpServletResponse response) {
        Long userID = userService.registerFinish(Long.parseLong(auth.getName()), finRegReq);
        sessionService.createSession(String.valueOf(userID), "USER", request, response);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest logReq, HttpServletRequest request,
            HttpServletResponse response) {

        Long userId = userService.login(logReq.getUsername(), logReq.getPassword());

        sessionService.createSession(String.valueOf(userId), "LOGIN_STARTED", request, response);

        return ResponseEntity.ok().build();
    }

    @PostMapping("logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false); // null if there is none
        if (session == null) {
            return ResponseEntity
                    .status(HttpStatus.SEE_OTHER)
                    .location(URI.create("/login"))
                    .build();
        }

        session.invalidate();

        return ResponseEntity
                .status(HttpStatus.SEE_OTHER)
                .location(URI.create("/login"))
                .build();
    }
}