package com.gorent.gorent.controllers.REST_API;

import java.lang.reflect.Parameter;
import java.net.URI;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.ChangeEmailRequest;
import com.gorent.gorent.DTOs.ChangePasswordRequest;
import com.gorent.gorent.DTOs.ChangePrivacySettings;
import com.gorent.gorent.DTOs.ChangeProfileValues;
import com.gorent.gorent.DTOs.DeleteAccountRequest;
import com.gorent.gorent.DTOs.FinishRegistrationRequest;
import com.gorent.gorent.DTOs.LoginRequest;
import com.gorent.gorent.DTOs.OtpInfo;
import com.gorent.gorent.DTOs.RegisterRequest;
import com.gorent.gorent.DTOs.Requires2FA;
import com.gorent.gorent.DTOs.ShortUserInfo;
import com.gorent.gorent.DTOs.UserData;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.exceptions.CurrentAndNewPasswordMatchException;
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
    private final com.gorent.gorent.repository.UserRepository userRepository;
    private final com.gorent.gorent.repository.VehicleRepository vehicleRepository;

    public AccountController(UserService userService, SessionService sessionService, AuthService authService,
            com.gorent.gorent.repository.UserRepository userRepository,
            com.gorent.gorent.repository.VehicleRepository vehicleRepository) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.userService = userService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @PostMapping("/register/start")
    public ResponseEntity<Void> registerStart(@RequestBody @Valid RegisterRequest reg_req, HttpServletRequest request,
            HttpServletResponse response) {
        long tempUserID = userService.registerStart(reg_req.getUsername(), reg_req.getEmail());

        sessionService.createSession(String.valueOf(tempUserID), request, response,
                Constants.Session.Roles.Registration.STARTED);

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
            HttpServletRequest req, HttpServletResponse res) {

        userService.deleteTempUser(Long.valueOf(auth.getName()));
        Long otpId = req.getSession(false).getAttribute(Constants.Session.Attributes.OTP_ID) instanceof Long l ? l
                : null;
        if (otpId != null)
            authService.deleteOTP(otpId);
        sessionService.endSession(req, res);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Requires2FA> login(@Valid @RequestBody LoginRequest logReq, HttpServletRequest request,
            HttpServletResponse response) {

        ShortUserInfo userInfo = userService.login(logReq.getUsername(), logReq.getPassword());

        if(userInfo.isRequires2FA()){
        sessionService.createSession(String.valueOf(userInfo.getUserID()), request, response,
                Constants.Session.Roles.Login.STARTED);

        OtpInfo otpInfo = authService.createOTP(String.valueOf(userInfo.getUserID()), userInfo.getEmail(),
                Otp.Purpose.LOGIN);

        authService.sendOTPToEmail(otpInfo.getOriginalCode(), userInfo.getEmail());

        request.getSession(false).setAttribute(Constants.Session.Attributes.OTP_ID, otpInfo.getOtpId());
        }else{
            sessionService.createSession(String.valueOf(userInfo.getUserID()), request, response,
                Constants.Session.Roles.BASIC_USER);
        }
        return ResponseEntity.ok(new Requires2FA(userInfo.isRequires2FA()));
    }

    @PostMapping("/login/cancel")
    public ResponseEntity<Void> cancelLogin(Authentication auth,
            HttpServletRequest req, HttpServletResponse res) {
        Long id = req.getSession(false).getAttribute(Constants.Session.Attributes.OTP_ID) instanceof Long l ? l : null;
        authService.deleteOTP(id);
        sessionService.endSession(req, res);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-profile-values")
    public ResponseEntity<Void> changeProfileValuesOfUser(@Valid @RequestBody ChangeProfileValues cupv,
            Authentication auth) {
        userService.changeUserProfileValues(Long.parseLong(auth.getName()), cupv);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-privacy-settings")
    public ResponseEntity<Void> changePrivacySettingsOfUser(@Valid @RequestBody ChangePrivacySettings cps,
            Authentication auth) {
        userService.changeUsersPrivacySettings(Long.parseLong(auth.getName()), cps);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/toggle-2fa")
    public ResponseEntity<Void> toggleUsers2FA(Authentication auth) {
        userService.toggleUsers2FA(Long.parseLong(auth.getName()));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest cpr, Authentication auth) {
        if (cpr.getCurrentPassword().equals(cpr.getNewPassword()))
            throw new CurrentAndNewPasswordMatchException();

        userService.changeUsersPassword(Long.parseLong(auth.getName()), cpr.getCurrentPassword(), cpr.getNewPassword());

        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-email")
    public ResponseEntity<Void> changeEmail(@Valid @RequestBody ChangeEmailRequest cer, Authentication auth,
            HttpServletRequest request) {
        Long otpId = userService.changeUsersEmail(Long.parseLong(auth.getName()), cer.getNewEmail(), cer.getPassword());
        var session = request.getSession(false);
        session.setAttribute(Constants.Session.Attributes.OTP_ID, otpId);
        session.setAttribute(Constants.Session.Attributes.NEW_EMAIL, cer.getNewEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> deleteAccount(@Valid @RequestBody DeleteAccountRequest deleteAccountRequest,
            Authentication auth) {
        userService.requestToDeleteUser(Long.parseLong(auth.getName()), deleteAccountRequest.getPassword());
        return ResponseEntity.ok().build();
    }

    @PostMapping("delete-cancel")
    public ResponseEntity<Void> cancelDeleteOfAccount(Authentication auth) {
        userService.cancelDeletion(Long.parseLong(auth.getName()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-data")
    public ResponseEntity<UserData> getUserData(Authentication auth) {
        return ResponseEntity.ok(userService.getUserData(Long.parseLong(auth.getName())));
    }

    /** Basic info about the logged-in user (used by the dashboard header). */
    @GetMapping
    public ResponseEntity<java.util.Map<String, Object>> me(Authentication auth) {
        var u = userRepository.findById(Long.parseLong(auth.getName()))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        var m = new java.util.LinkedHashMap<String, Object>();
        m.put("username", u.getUsername());
        m.put("firstName", u.getFirstName());
        m.put("lastName", u.getLastName());
        m.put("fullName", u.getFirstName() + " " + u.getLastName());
        m.put("email", u.getEmail());
        return ResponseEntity.ok(m);
    }

    /** All vehicles owned by the logged-in user, with their status (dashboard lists). */
    @GetMapping("/vehicles")
    public ResponseEntity<java.util.List<java.util.Map<String, Object>>> myVehicles(Authentication auth) {
        var out = new java.util.ArrayList<java.util.Map<String, Object>>();
        for (var v : vehicleRepository.findByOwnerId(Long.parseLong(auth.getName()))) {
            var m = new java.util.LinkedHashMap<String, Object>();
            m.put("vehicleId", v.getId());
            m.put("make", v.getMake());
            m.put("model", v.getModel());
            m.put("vehicleStatus", v.getVehicleStatus().name());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }
}
