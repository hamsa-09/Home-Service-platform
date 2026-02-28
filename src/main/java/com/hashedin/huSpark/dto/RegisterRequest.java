package com.hashedin.huSpark.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for user registration requests.
 * Contains minimal fields required for Milestone 1.
 */
public class RegisterRequest {

    @NotBlank
    private String phone;

    private String email;

    @NotBlank
    private String fullName;

    @NotBlank
    private String password;

    private String role; // ROLE_CUSTOMER or ROLE_EXPERT

    // getters and setters
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
