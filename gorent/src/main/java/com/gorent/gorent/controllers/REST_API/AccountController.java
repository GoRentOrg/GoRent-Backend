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
import com.gorent.gorent.DTOs.OtpInfo;
import com.gorent.gorent.DTOs.RegisterRequest;
import com.gorent.gorent.DTOs.ShortUserInfo;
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
        
        OtpInfo otpInfo = authService.createOTP(String.valueOf(tempUserID), reg_req.getEmail(), Otp.Purpose.SIGNUP);

        authService.sendOTPToEmail(otpInfo.getOriginalCode(), reg_req.getEmail());

        request.getSession(false).setAttribute("OTP_ID", otpInfo.getOtpId());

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

        ShortUserInfo userInfo = userService.login(logReq.getUsername(), logReq.getPassword());

        sessionService.createSession(String.valueOf(userInfo.getUserID()), "LOGIN_STARTED", request, response);

        OtpInfo otpInfo = authService.createOTP(String.valueOf(userInfo.getUserID()), userInfo.getEmail(), Otp.Purpose.LOGIN);

        authService.sendOTPToEmail(otpInfo.getOriginalCode(), userInfo.getEmail());

        request.getSession(false).setAttribute("OTP_ID", otpInfo.getOtpId());

        return ResponseEntity.ok().build();
    }
}