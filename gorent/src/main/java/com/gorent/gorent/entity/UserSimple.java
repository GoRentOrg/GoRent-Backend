package com.gorent.gorent.entity;

public class UserSimple {

    private final Long userId;
    private final String username;
    private final String email;
    private final String passwordHash;

    public UserSimple(Long userId, String username, String email, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public static UserSimple from(UserAccount user) {
        return new UserSimple(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash());
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}