package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "temp_users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_temp_users_username", columnNames = "username")
        })
public class TempUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temp_id")
    private Long id;

    @Column(name = "username", length = 30, nullable = false)
    private String username;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "expire_at", nullable = false)
    private Instant expireAt;

    @Column(name = "verified", nullable = false)
    private Boolean verified = false;

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public TempUser(String username, String email, Instant expireAt) {
        this.username = username;
        this.email = email;
        this.expireAt = expireAt;
}

    public TempUser() {
    }

    public Long getId() { return id; }
    public void setId(Long tempId) { this.id = tempId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Instant getExpireAt() { return expireAt; }
    public void setExpireAt(Instant expireAt) { this.expireAt = expireAt; }
}