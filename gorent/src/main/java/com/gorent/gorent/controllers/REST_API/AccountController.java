package com.gorent.gorent.controllers.REST_API;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.RegisterRequest;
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

    public AccountController(UserService userService, SessionService sessionService) {
        this.userService = userService;
        this.sessionService = sessionService;
    }

    @PostMapping("/register/start")
    public ResponseEntity<Void> registerStart(@RequestBody @Valid RegisterRequest reg_req, HttpServletRequest request,
            HttpServletResponse response) {
        long tempUserID = userService.registerStart(reg_req.getUsername(), reg_req.getEmail());
        sessionService.createSession(String.valueOf(tempUserID), "REG_STARTED", request, response);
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
}
