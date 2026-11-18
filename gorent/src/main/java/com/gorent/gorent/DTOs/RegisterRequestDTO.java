package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequestDTO {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters long")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    public RegisterRequestDTO(
            @NotBlank(message = "Username is required") @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters long") String username,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(
            @NotBlank(message = "Username is required") @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters long") String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email) {
        this.email = email;
    }
}
