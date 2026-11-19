package com.gorent.gorent.entity;

public class UserSimple {

    private final Long userId;
    private final String username;
    private final String email;

    public UserSimple(String username, String email) {
        this.userId = null;
        this.username = username;
        this.email = email;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
}