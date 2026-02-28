package com.hashedin.huSpark.service;


import com.hashedin.huSpark.dto.LoginRequest;
import com.hashedin.huSpark.dto.RegisterRequest;
import com.hashedin.huSpark.dto.RegisterResponse;
import com.hashedin.huSpark.dto.TokenResponse;

/**
 * Authentication service contract for Milestone 1.
 *
 * Implementations should provide user registration and credential-based login.
 */
public interface AuthService {
    /** Register a user and return a user-friendly response. */
    public RegisterResponse register(RegisterRequest request);

    /** Authenticate and return a token response. */
    public TokenResponse login(LoginRequest request);

}
