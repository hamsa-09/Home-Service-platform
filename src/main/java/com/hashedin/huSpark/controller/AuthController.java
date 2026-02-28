package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.LoginRequest;
import com.hashedin.huSpark.dto.RegisterRequest;
import com.hashedin.huSpark.dto.RegisterResponse;
import com.hashedin.huSpark.dto.TokenResponse;
import com.hashedin.huSpark.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication controller exposing registration and login endpoints.
 * Public endpoints:
 *  - POST /api/auth/register
 *  - POST /api/auth/login
 *  - POST /api/auth/logout (noop / placeholder)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register endpoint. Accepts a {@link RegisterRequest} and returns a registration response on success.
     */
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.debug("POST /api/auth/register for {}", request.getPhone());
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login endpoint. Accepts {@link LoginRequest} and returns JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        log.debug("POST /api/auth/login for {}", request.getPhone());
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok(token);
    }

    // Logout can be implemented client-side by deleting token; provide a 204 endpoint placeholder
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
