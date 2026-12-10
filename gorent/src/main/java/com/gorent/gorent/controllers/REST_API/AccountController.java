package com.gorent.gorent.controllers.REST_API;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.ChangeUserProfileValues;
import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.LoginRequest;
import com.gorent.gorent.DTOs.OtpInfo;
import com.gorent.gorent.DTOs.RegisterRequest;
import com.gorent.gorent.DTOs.ShortUserInfo;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.services.AuthService;
import com.gorent.gorent.services.SessionService;
import com.gorent.gorent.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
        
        sessionService.createSession(String.valueOf(tempUserID), request, response, Constants.Session.Roles.Registration.STARTED);
        
        OtpInfo otpInfo = authService.createOTP(String.valueOf(tempUserID), reg_req.getEmail(), Otp.Purpose.SIGNUP);

        authService.sendOTPToEmail(otpInfo.getOriginalCode(), reg_req.getEmail());

        var session = request.getSession(false);
        session.setAttribute(Constants.Session.Attributes.OTP_ID, otpInfo.getOtpId());
        session.setMaxInactiveInterval(Constants.Session.Roles.Registration.STARTED_INACTIVITY);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register/finish")
    public ResponseEntity<Void> registerFinish(@Valid @RequestBody FinishRegistrationRequest finRegReq,
            Authentication auth, HttpServletRequest request,
            HttpServletResponse response) {
        Long userID = userService.registerFinish(Long.parseLong(auth.getName()), finRegReq);
        sessionService.createSession(String.valueOf(userID), request, response, Constants.Session.Roles.BASIC_USER);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/register/cancel")
    public ResponseEntity<Void> cancelRegister(Authentication auth,
                                   HttpServletRequest req, HttpServletResponse res){
        
        userService.deleteTempUser(Long.valueOf(auth.getName()));
        Long otpId = req.getSession(false).getAttribute(Constants.Session.Attributes.OTP_ID) instanceof Long l? l : null;
        if (otpId != null)
            authService.deleteOTP(otpId);
        sessionService.endSession(req, res);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest logReq, HttpServletRequest request,
            HttpServletResponse response) {

        ShortUserInfo userInfo = userService.login(logReq.getUsername(), logReq.getPassword());

        sessionService.createSession(String.valueOf(userInfo.getUserID()), request, response, Constants.Session.Roles.Login.STARTED);

        OtpInfo otpInfo = authService.createOTP(String.valueOf(userInfo.getUserID()), userInfo.getEmail(), Otp.Purpose.LOGIN);

        authService.sendOTPToEmail(otpInfo.getOriginalCode(), userInfo.getEmail());

        request.getSession(false).setAttribute(Constants.Session.Attributes.OTP_ID, otpInfo.getOtpId());

        return ResponseEntity.ok().build();
    }

    @PostMapping ("/login/cancel")
    public ResponseEntity<Void> cancelLogin(Authentication auth,
                                   HttpServletRequest req, HttpServletResponse res){
        Long id = req.getSession(false).getAttribute(Constants.Session.Attributes.OTP_ID) instanceof Long l? l : null;
        authService.deleteOTP(id);
        sessionService.endSession(req, res);
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/change-profile-values")
    public ResponseEntity<Void> changeProfileValuesOfUser(Authentication auth, @Valid ChangeUserProfileValues cupv){
        userService.changeUserProfileValues(Long.parseLong(auth.getName()), cupv);
        return ResponseEntity.ok().build();
    }
}