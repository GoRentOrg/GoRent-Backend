package com.gorent.gorent.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OtpVerifyRequest {
    @NotBlank(message = "OTP cannot be empty")
    @Size(min = 6, max = 6)
    private String otp;

    public OtpVerifyRequest(@NotBlank(message = "OTP cannot be empty") @Size(min = 6, max = 6) String otp) {
        this.otp = otp;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
