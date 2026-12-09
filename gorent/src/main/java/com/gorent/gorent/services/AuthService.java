package com.gorent.gorent.services;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import javax.management.RuntimeOperationsException;
import javax.naming.OperationNotSupportedException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.OtpInfo;
import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.entity.TempUser;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.OtpRepository;
import com.gorent.gorent.repository.TempUserRepository;
import com.gorent.gorent.repository.UserRepository;

@Service 
public class AuthService {
    private final OtpHasher otpHasher;
    private final EmailService emailService;
    private final OtpRepository otpRepo;
    private final UserRepository userRepo;
    private final TempUserRepository tempUserRepo;
    
    public AuthService(OtpHasher otpHasher, EmailService emailService, OtpRepository otpRepo, UserRepository userRepo, TempUserRepository tempUserRepo) {
        this.otpHasher = otpHasher;
        this.emailService = emailService;
        this.otpRepo = otpRepo;
        this.userRepo = userRepo;
        this.tempUserRepo = tempUserRepo;
    }

    public void sendOTPToEmail(String otp, String email){
        emailService.sendHtml(email, "Email Verification One-Time passcode", "email/otp-verification.html", Map.of("code", otp));
    }

    @Transactional
    public OtpInfo createOTP(String forUser, String email, Otp.Purpose purpose){
        String originalOTP = otpHasher.generateCode();
        
        User user = null;

        if (purpose.compareTo(Otp.Purpose.SIGNUP) != 0)
            user = userRepo.findById(Long.parseLong(forUser)).orElseThrow(()-> new ResourceNotFoundException("User", forUser));

        Otp otp = new Otp(user, purpose, otpHasher.hash(forUser, purpose, originalOTP), Instant.now().plusSeconds(60 * 15)); // 15 minute expire time

        Long otpId = otpRepo.save(otp).getId();
        
        return new OtpInfo(otpId, originalOTP);
    }

    @Transactional 
    public Otp.Purpose validateOTP(Long otpID, String forUser, String OtpCode){
        Otp otp = otpRepo.findById(otpID)
            .orElseThrow(()-> new ResourceNotFoundException("OTP", otpID));
        
        if(otp.getExpiresAt().isBefore(Instant.now()))
            throw new IllegalStateException("OTP has expired");

        if(!otpHasher.matches(forUser, otp.getPurpose(), OtpCode, otp.getCodeHash())){
            otp.setAttempts(otp.getAttempts() + 1);   
            otpRepo.save(otp); 
            return null;
        }

        Otp.Purpose purpose = otp.getPurpose();
        otpRepo.delete(otp);
        
        return purpose;
    }

    @Transactional 
    public Long regenerateOtp(Long otpID, String userId){
        Otp otp = otpRepo.findById(otpID)
            .orElseThrow(()-> new ResourceNotFoundException("OTP", otpID));
        
        String newOTP = otpHasher.generateCode();
        
        otp.renew(otpHasher.hash(userId, otp.getPurpose(), newOTP), Instant.now().plusSeconds(60 * 15)); // 15 minute expire time
        
        Long otpId = otpRepo.save(otp).getId();

        String email;
        
        User otpUser = otp.getUser();
        if (otpUser != null && Long.parseLong(userId) == otpUser.getId())
            email = otpUser.getEmail();
        else
            email = tempUserRepo.findById(Long.parseLong(userId)).orElseThrow(() -> new ResourceNotFoundException("User", userId)).getEmail();

        emailService.sendHtml(email, "Email Verification One-Time passcode", "email/otp-verification.html", Map.of("code", newOTP));

        return otpId;
    }

    @Transactional 
    public void deleteOTP(Long otpID){
        otpRepo.deleteById(otpID);
    }

    // currently not supported or implemented
    public void verifyUser(){
        throw new UnsupportedOperationException();
    }

    // currently not supported or implemented
    public void verifyVehicle(){
        throw new UnsupportedOperationException();
    }
}
