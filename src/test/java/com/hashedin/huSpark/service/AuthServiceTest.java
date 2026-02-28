package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.LoginRequest;
import com.hashedin.huSpark.dto.RegisterRequest;
import com.hashedin.huSpark.dto.RegisterResponse;
import com.hashedin.huSpark.dto.TokenResponse;
import com.hashedin.huSpark.exception.UserAlreadyExistsException;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.security.JwtUtil;
import com.hashedin.huSpark.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthenticationManager authenticationManager;
    private AuthService authService;

    @BeforeEach
    void setup() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        authenticationManager = mock(AuthenticationManager.class);

        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtUtil, authenticationManager);
    }

    @Test
    void register_createsUserAndReturnsToken() {
        RegisterRequest req = new RegisterRequest();
        req.setPhone("1234567890");
        req.setFullName("Test User");
        req.setPassword("password");

        when(userRepository.existsByPhone(req.getPhone())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(jwtUtil.generateToken(req.getPhone())).thenReturn("token123");
        when(jwtUtil.getExpirationMs()).thenReturn(3600000L);

        RegisterResponse resp = authService.register(req);
        assertNotNull(resp);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals(req.getPhone(), saved.getPhone());
        assertEquals("hashed", saved.getPassword());
    }

    @Test
    void register_throwsWhenPhoneExists() {
        RegisterRequest req = new RegisterRequest();
        req.setPhone("1234567890");
        when(userRepository.existsByPhone(req.getPhone())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(req));
    }

    @Test
    void login_success() {
        LoginRequest req = new LoginRequest();
        req.setPhone("+911234567890");
        req.setPassword("password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(req.getPhone(), null));
        when(jwtUtil.generateToken(req.getPhone())).thenReturn("token123");
        when(jwtUtil.getExpirationMs()).thenReturn(3600000L);

        TokenResponse t = authService.login(req);
        assertNotNull(t);
        assertEquals("token123", t.getToken());
    }

    @Test
    void login_badCredentials() {
        LoginRequest req = new LoginRequest();
        req.setPhone("1234567890");
        req.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThrows(BadCredentialsException.class, () -> authService.login(req));
    }
}
