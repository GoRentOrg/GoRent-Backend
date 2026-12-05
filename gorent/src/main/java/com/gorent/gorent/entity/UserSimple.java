package com.gorent.gorent.entity;

public class UserSimple {

    private final Long id;
    private final String username;
    private final String email;
    private final String passwordHash;

    public UserSimple(Long id, String username, String email, String passwordHash) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public static UserSimple from(User user) {
        return new UserSimple(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash());
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}