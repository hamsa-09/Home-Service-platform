package com.hashedin.huSpark.dto;

/**
 * Simple DTO returned after successful registration (Milestone 1).
 */
public class RegisterResponse {
    private String message;

    public RegisterResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
