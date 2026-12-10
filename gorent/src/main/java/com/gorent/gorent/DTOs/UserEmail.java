package com.gorent.gorent.DTOs;

public class UserEmail {

    private String email;
    private String username;
    private String domain;

    public UserEmail(String email) {
        setEmail(email);
    }

    public void setEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        int at = email.lastIndexOf('@');
        if (at <= 0 || at == email.length() - 1) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        this.email = email;
        this.username = email.substring(0, at);
        this.domain = email.substring(at + 1);
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getDomain() {
        return domain;
    }
}