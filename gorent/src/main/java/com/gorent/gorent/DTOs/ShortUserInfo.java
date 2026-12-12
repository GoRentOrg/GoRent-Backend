package com.gorent.gorent.DTOs;

public class ShortUserInfo {

    private Long userID;
    private String username;
    private String email;
    private String password;
    private boolean requires2FA;
    public boolean isRequires2FA() {
        return requires2FA;
    }
    public void setRequires2FA(boolean requires2fa) {
        requires2FA = requires2fa;
    }
    public ShortUserInfo(Long userID, String username, String email, String password, boolean requires2FA) {
        this.userID = userID;
        this.username = username;
        this.email = email;
        this.password = password;
        this.requires2FA = requires2FA;
    }
    public Long getUserID() {
        return userID;
    }
    public void setUserID(Long userID) {
        this.userID = userID;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
}
