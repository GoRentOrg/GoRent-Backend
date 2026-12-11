package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DeleteAccountRequest {
    @NotBlank
        @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
        @Pattern (
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).*$",
                message = "Password must contain a lowercase letter, an uppercase letter, a digit and a special character")
        String password;

    public DeleteAccountRequest(
            @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).*$", message = "Password must contain a lowercase letter, an uppercase letter, a digit and a special character") String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
