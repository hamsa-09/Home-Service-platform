package com.hashedin.huSpark.security;

import com.hashedin.huSpark.service.AppUserDetailsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AppUserDetailsService userDetailsService;

    private JwtAuthenticationFilter filter;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        filter = new JwtAuthenticationFilter(jwtUtil, userDetailsService);
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void doFilter_setsAuthentication_whenTokenValid() throws Exception {
        String token = "tok123";
        String username = "+911234567890";

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        when(jwtUtil.extractUsername(token)).thenReturn(username);
        when(jwtUtil.validateToken(token)).thenReturn(true);

        UserDetails uds = new User(username, "pwd", Collections.singleton(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        when(userDetailsService.loadUserByUsername(username)).thenReturn(uds);

        filter.doFilter(req, resp, chain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication(), "Authentication should be set in SecurityContext");
        assertEquals(username, SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
