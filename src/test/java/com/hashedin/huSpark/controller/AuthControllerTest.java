package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.LoginRequest;
import com.hashedin.huSpark.dto.RegisterRequest;
import com.hashedin.huSpark.dto.RegisterResponse;
import com.hashedin.huSpark.dto.TokenResponse;
import com.hashedin.huSpark.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_returnsCreated() {
        RegisterRequest req = new RegisterRequest();
        req.setPhone("+911234567890");
        req.setPassword("pass");
        req.setFullName("Tester");

        RegisterResponse respDto = new RegisterResponse("User registered successfully");
        when(authService.register(any(RegisterRequest.class))).thenReturn(respDto);

        ResponseEntity<RegisterResponse> resp = authController.register(req);

        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertEquals("User registered successfully", resp.getBody().getMessage());
    }

    @Test
    void testLogin_returnsToken() {
        LoginRequest req = new LoginRequest();
        req.setPhone("+911234567890");
        req.setPassword("pass");

        TokenResponse token = new TokenResponse("tok123", 3600000L);
        when(authService.login(any(LoginRequest.class))).thenReturn(token);

        ResponseEntity<TokenResponse> resp = authController.login(req);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("tok123", resp.getBody().getToken());
    }

    @Test
    void testLogout_returnsNoContent() {
        ResponseEntity<Void> resp = authController.logout();
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }
}
