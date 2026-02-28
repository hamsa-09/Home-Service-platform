package com.hashedin.huSpark.dto;

import jakarta.validation.constraints.NotBlank;

public class JobStartRequest {
    @NotBlank
    private String otp;

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
