package com.gorent.gorent.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import java.time.LocalDateTime;

@Entity
@DynamicUpdate
@DynamicInsert
@Table(name = "temp_users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_temp_users_username", columnNames = "username"),
                @UniqueConstraint(name = "uq_temp_users_email", columnNames = "email")
        })
public class TempUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temp_id")
    private Long tempId;

    @Column(name = "username", length = 30, nullable = false)
    private String username;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "expire_at", nullable = false)
    private LocalDateTime expireAt;

    public TempUser() {
    }

    public Long getTempId() { return tempId; }
    public void setTempId(Long tempId) { this.tempId = tempId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getExpireAt() { return expireAt; }
    public void setExpireAt(LocalDateTime expireAt) { this.expireAt = expireAt; }
}

//TempUser vs PENDING_VERIFICATION — pick ONE. His DDL comment says "Registration uses a PENDING_VERIFICATION user row before OTP insertion",
// while your note says add temp_users. These are two homes for the same thing. Also: your 4-field temp_users has no password_hash,
// so a registration couldn't complete from it. My recommendation: skip temp_users, keep users rows with PENDING_VERIFICATION + an OTPRequests row of type register
// .  included TempUser.java anyway

//rename 'Login','register','email change LOGIN, REGISTER, EMAIL_CHANGE
//