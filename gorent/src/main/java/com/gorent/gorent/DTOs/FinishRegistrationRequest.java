package com.gorent.gorent.DTOs;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class FinishRegistrationRequest {

    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$", message = "Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character")
    private String password;

    @NotBlank
    @Size(min = 2, max = 50, message = "Nickname must be between 3 and 100 characters")
    private String fname;

    @NotBlank
    @Size(min = 2, max = 50, message = "Nickname must be between 3 and 100 characters")
    private String lname;

    @jakarta.validation.constraints.NotNull(message = "Please choose your city")
    @jakarta.validation.constraints.Positive
    private Long location; // street id; the street itself is picked automatically from the chosen city

    // Date of birth
    @NotNull(message = "Date of birth is required")
    @AgeRange(min = 18, max = 120)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dob;

    @NotBlank(message = "Phone number is required")
    @Size(min = 6, max = 16, message = "Phone number must be between 6 and 16 characters")
    @SaudiPhone(mobileOnly = false, message = "Phone number must be from Saudi Arabia")
    private String phone;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
}
