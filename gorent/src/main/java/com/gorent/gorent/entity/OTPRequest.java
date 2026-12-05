package com.gorent.gorent.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import java.time.LocalDate;

/** One outstanding OTP per user (PK = user_id). Hash stored raw-binary. */
@Entity
@DynamicUpdate
@DynamicInsert
@Table(name = "OTPRequests")
public class OTPRequest {

    public enum OtpType {
        LOGIN, REGISTER, EMAIL_CHANGE
    }

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Column(name = "OTPHashed", nullable = false, columnDefinition = "BINARY(126)")
    private byte[] otpHashed;

    @Enumerated(EnumType.STRING)
    @Column(name = "OTPType", nullable = false, length = 20)
    private OtpType otpType;

    @Column(name = "TTL", nullable = false)
    private LocalDate ttl;

    public OTPRequest() {
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }

    public byte[] getOtpHashed() { return otpHashed; }
    public void setOtpHashed(byte[] otpHashed) { this.otpHashed = otpHashed; }

    public OtpType getOtpType() { return otpType; }
    public void setOtpType(OtpType otpType) { this.otpType = otpType; }

    public LocalDate getTtl() { return ttl; }
    public void setTtl(LocalDate ttl) { this.ttl = ttl; }
}
// must change names in schema
//change userID to user_id