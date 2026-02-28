package com.hashedin.huSpark.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    @Test
    void generateAndValidateToken_happyPath() {
        String secret = "0123456789abcdef0123456789abcdef"; // 32 bytes
        long expMs = 1000L * 60 * 60;
        JwtUtil jwtUtil = new JwtUtil(secret, expMs);

        String token = jwtUtil.generateToken("+911234567890");
        assertNotNull(token);

        boolean valid = jwtUtil.validateToken(token);
        assertTrue(valid);

        String username = jwtUtil.extractUsername(token);
        assertEquals("+911234567890", username);
    }

    @Test
    void validateToken_invalidToken() {
        String secret = "0123456789abcdef0123456789abcdef";
        JwtUtil jwtUtil = new JwtUtil(secret, 1000L);

        boolean valid = jwtUtil.validateToken("not.a.token");
        assertFalse(valid);
    }
}
