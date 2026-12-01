package com.gorent.gorent.services;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.repository.OtpRepository;

@Service 
public class AuthService {
    private final OtpHasher otpHasher;
    private final EmailService emailService;
    private final OtpRepository otpRepo;
    
    public AuthService(OtpHasher otpHasher, EmailService emailService, OtpRepository otpRepo) {
        this.otpHasher = otpHasher;
        this.emailService = emailService;
        this.otpRepo = otpRepo;
    }

    @Transactional
    public long sendOTPToEmail(String forUser, String email, Otp.Purpose purpose){
        String originalOTP = otpHasher.generateCode();
        
        String hashedOTP = otpHasher.hash(forUser, purpose, originalOTP);
        
        Otp otp = new Otp(null, purpose, hashedOTP, Instant.now().plusSeconds(60 * 15)); // 15 minute expire time

        Long otpId = otpRepo.save(otp).getId();

        emailService.sendHtml(email, "Email Verification One-Time passcode", "email/otp-verification.html", Map.of("code", originalOTP));
        
        return otpId;
    }

    @Transactional 
    public void validateOTP(String OTP){
        
    }
}
