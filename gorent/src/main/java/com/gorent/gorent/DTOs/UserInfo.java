package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserInfo extends RegisterRequest {

    public UserInfo(
            @NotBlank(message = "Username is required") @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters long") String username,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email) {
        super(username, email);
    }

}
