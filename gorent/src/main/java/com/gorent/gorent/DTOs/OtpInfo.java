package com.gorent.gorent.DTOs;

public class OtpInfo {
    private Long otpId;
    private String originalCode;
    public OtpInfo(Long otpId, String originalCode) {
        this.otpId = otpId;
        this.originalCode = originalCode;
    }
    public Long getOtpId() {
        return otpId;
    }
    public void setOtpId(Long otpId) {
        this.otpId = otpId;
    }
    public String getOriginalCode() {
        return originalCode;
    }
    public void setOriginalCode(String originalCode) {
        this.originalCode = originalCode;
    }
}
