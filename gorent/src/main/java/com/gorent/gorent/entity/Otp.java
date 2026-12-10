package com.gorent.gorent.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Entity
@Table(name = "otp")
public class Otp {

    public enum Purpose { SIGNUP, PASSWORD_RESET, EMAIL_CHANGE, GENERAL, LOGIN }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") // nullable for pre-registration
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32, columnDefinition = "varchar(32)")
    private Purpose purpose;

    @Column(name = "code_hash", nullable = false, length = 100)
    private String codeHash;

    @Column(name = "expires_at", nullable = false, columnDefinition = "datetime(6)")
    private Instant expiresAt;

    @Column(nullable = false)
    private int attempts;

    protected Otp() {} // required by JPA

    public Otp(User user, Purpose purpose,
               String codeHash, Instant expiresAt) {
        this.user = user;
        this.purpose = purpose;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
    }

    /** Replaces the old code on resend. */
    public void renew(String codeHash, Instant expiresAt) {
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }

    public void recordFailedAttempt() {
        attempts++;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Purpose getPurpose() { return purpose; }
    public String getCodeHash() { return codeHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public int getAttempts() { return attempts; }

    public void setUser(User user) {
        this.user = user;
    }

    public void setPurpose(Purpose purpose) {
        this.purpose = purpose;
    }

    public void setCodeHash(String codeHash) {
        this.codeHash = codeHash;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }
}