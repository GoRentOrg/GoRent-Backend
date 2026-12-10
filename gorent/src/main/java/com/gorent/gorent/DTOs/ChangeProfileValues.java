package com.gorent.gorent.DTOs;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ChangeProfileValues {
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    @Pattern (regexp = "(?s).*\\S.*", message = "First name must not be blank")
    String fname;
    @Pattern (regexp = "(?s).*\\S.*", message = "Last name must not be blank")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    String lname;

    @PositiveOrZero 
    Long location;

    @AgeRange(min = 18, max = 120)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dob;

    @Pattern (regexp = "(?s).*\\S.*", message = "Nickname must not be blank")
    @Size(min = 3, max = 50, message = "Nickname must be between 3 and 50 characters")
    String nickname;
    
    Boolean deleteNickname = false; 

    @Pattern (regexp = "(?s).*\\S.*", message = "Phone number must not be blank")
    @Size(min = 6, max = 16, message = "Phone number must be between 6 and 16 characters")
    @SaudiPhone(mobileOnly = false, message = "Phone number must be from Saudi Arabia")
    String phoneNumber;
    
    Boolean deletePhoneNumber = false;

    public ChangeProfileValues(
            @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters") @Pattern(regexp = "(?s).*\\S.*", message = "First name must not be blank") String fname,
            @Pattern(regexp = "(?s).*\\S.*", message = "Last name must not be blank") @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters") String lname,
            @PositiveOrZero Long location, LocalDate dob,
            @Size(min = 3, max = 50, message = "Nickname must be between 3 and 50 characters") String nickname,
            Boolean deleteNickname,
            @Size(min = 6, max = 16, message = "Phone number must be between 6 and 16 characters") String phoneNumber,
            Boolean deletePhoneNumber) {
        this.fname = fname;
        this.lname = lname;
        this.location = location;
        this.dob = dob;
        this.nickname = nickname;
        this.deleteNickname = deleteNickname == null? false : deleteNickname;
        this.phoneNumber = phoneNumber;
        this.deletePhoneNumber = deletePhoneNumber == null? false : deletePhoneNumber;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public Long getLocation() {
        return location;
    }

    public void setLocation(Long location) {
        this.location = location;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Boolean getDeleteNickname() {
        return deleteNickname;
    }

    public void setDeleteNickname(Boolean deleteNickname) {
        this.deleteNickname = deleteNickname;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Boolean getDeletePhoneNumber() {
        return deletePhoneNumber;
    }

    public void setDeletePhoneNumber(Boolean deletePhoneNumber) {
        this.deletePhoneNumber = deletePhoneNumber;
    } 
}
