package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OtpVerifyRequest {
    @NotBlank(message = "OTP cannot be empty")
    @Size(min = 6, max = 6)
    private String code;

    public OtpVerifyRequest(@NotBlank(message = "OTP cannot be empty") @Size(min = 6, max = 6) String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
