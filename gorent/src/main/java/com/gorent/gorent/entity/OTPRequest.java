package com.gorent.gorent.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import java.time.LocalDateTime;

/**
 * Standalone OTP row (own request_id). user_id is nullable:
 * REGISTER OTPs belong to a pending temp registration, not a user yet.
 * otp_hash stores the hex-encoded SHA-256 of the code.
 */
@Entity
@DynamicUpdate
@DynamicInsert
@Table(name = "otp_request")
public class OTPRequest {

    public enum OtpType {
        LOGIN, REGISTER, EMAIL_CHANGE, PASSWORD_CHANGE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "otp_hash", length = 100, nullable = false)
    private String otpHash;

    // NULL for REGISTER-type OTPs (temp registration has no user row yet)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Enumerated(EnumType.STRING)
    @Column(name = "otp_type", nullable = false, length = 20)
    private OtpType otpType;

    @Column(name = "ttl", nullable = false)
    private LocalDateTime ttl;

    public OTPRequest() {
    }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getOtpHash() { return otpHash; }
    public void setOtpHash(String otpHash) { this.otpHash = otpHash; }

    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }

    public OtpType getOtpType() { return otpType; }
    public void setOtpType(OtpType otpType) { this.otpType = otpType; }

    public LocalDateTime getTtl() { return ttl; }
    public void setTtl(LocalDateTime ttl) { this.ttl = ttl; }
}