package com.gorent.gorent.services;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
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
    public Long sendOTPToEmail(String forUser, String email, Otp.Purpose purpose){
        String originalOTP = otpHasher.generateCode();
        
        String hashedOTP = otpHasher.hash(forUser, purpose, originalOTP);
        
        Otp otp = new Otp(null, purpose, hashedOTP, Instant.now().plusSeconds(60 * 15)); // 15 minute expire time

        Long otpId = otpRepo.save(otp).getId();

        emailService.sendHtml(email, "Email Verification One-Time passcode", "email/otp-verification.html", Map.of("code", originalOTP));
        
        return otpId;
    }

    @Transactional 
    public Otp.Purpose validateOTP(Long otpID, String forUser, String OtpCode){
        Otp otp = otpRepo.findById(otpID)
            .orElseThrow(()-> new ResourceNotFoundException("OTP", otpID));
        
        if(otp.getExpiresAt().isBefore(Instant.now()))
            throw new IllegalStateException("OTP has expired");

        if(!otpHasher.matches(forUser, otp.getPurpose(), OtpCode, otp.getCodeHash()))
            throw new ResourceNotFoundException("OTP", otpID);

        otp.setAttempts(otp.getAttempts() + 1);
        return otpRepo.save(otp).getPurpose();
    }

    @Transactional 
    public Long regenerateOtp(Long otpID, String userId){
        Otp otp = otpRepo.findById(otpID)
            .orElseThrow(()-> new ResourceNotFoundException("OTP", otpID));
        
        otp.renew(otpHasher.hash(userId, otp.getPurpose(), otpHasher.generateCode()), Instant.now().plusSeconds(60 * 15)); // 15 minute expire time
        return otpRepo.save(otp).getId();
    }
}
