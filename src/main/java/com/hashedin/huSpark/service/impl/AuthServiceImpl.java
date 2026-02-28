package com.hashedin.huSpark.service.impl;


import com.hashedin.huSpark.dto.LoginRequest;
import com.hashedin.huSpark.dto.RegisterRequest;
import com.hashedin.huSpark.dto.RegisterResponse;
import com.hashedin.huSpark.dto.TokenResponse;
import com.hashedin.huSpark.exception.UserAlreadyExistsException;
import com.hashedin.huSpark.model.Role;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.security.JwtUtil;
import com.hashedin.huSpark.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service implementation for authentication-related operations (Milestone 1).
 *
 * Responsibilities:
 * - Register new users (customers/experts) with unique phone numbers.
 * - Authenticate users and generate JWT tokens on successful login.
 *
 * Implementation details:
 * - Passwords are hashed using the injected {@code PasswordEncoder}.
 * - JWTs are produced via {@code JwtUtil}.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register a new user.
     *
     * Validation rules (simple, Milestone 1):
     * - phone must be provided and be 10 digits (numeric).
     * - phone must be unique.
     *
     * @param request register request DTO
     * @return RegisterResponse containing a success message
     * @throws UserAlreadyExistsException if the phone is already registered
     * @throws IllegalArgumentException if phone is missing or invalid
     */
    public RegisterResponse register(RegisterRequest request) {
        log.info("Register request for phone={}", request.getPhone());
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }

        // basic numeric + length validation (10 digits expected)
        String normalized = request.getPhone().replaceAll("\\D", "");
        if (normalized.length() != 10) {
            throw new IllegalArgumentException("Phone number must contain 10 digits");
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            log.warn("Attempt to register existing phone={}", request.getPhone());
            throw new UserAlreadyExistsException("Phone already registered: " + request.getPhone());
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // default to CUSTOMER if not set or invalid
        Role role = Role.ROLE_CUSTOMER;
        if (request.getRole() != null) {
            try {
                role = Role.valueOf(request.getRole());
            } catch (IllegalArgumentException ex) {
                // keep default ROLE_CUSTOMER
            }
        }
        user.setRole(role);

        userRepository.save(user);

        log.info("User registered phone={} id={}", user.getPhone(), user.getId());
        return new RegisterResponse("User registered successfully");
    }

    /**
     * Authenticate the user by phone and password and return a token response.
     *
     * @param request login request DTO
     * @return TokenResponse containing a JWT token and expiry in ms
     * @throws BadCredentialsException if authentication fails
     */
    public TokenResponse login(LoginRequest request) {
        log.info("Login attempt for phone={}", request.getPhone());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getPhone(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            log.warn("Bad credentials for phone={}", request.getPhone());
            throw ex;
        }

        String token = jwtUtil.generateToken(request.getPhone());
        log.info("Login succeeded for phone={}", request.getPhone());
        return new TokenResponse(token, jwtUtil.getExpirationMs());
    }
}
