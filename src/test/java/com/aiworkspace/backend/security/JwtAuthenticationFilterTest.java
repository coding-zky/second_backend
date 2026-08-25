package com.aiworkspace.backend.security;

import com.aiworkspace.backend.repository.TokenBlacklistRepository;
import com.aiworkspace.backend.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    private JwtUtil jwtUtil;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(
                "test-secret-key-for-unit-tests-only-must-be-at-least-256-bits-long-key",
                86400000,
                604800000
        );
        filter = new JwtAuthenticationFilter(jwtUtil, tokenBlacklistRepository);
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSetAuthenticationWhenValidTokenProvided() throws Exception {
        String token = jwtUtil.generateAccessToken(1L, "test@example.com");

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(tokenBlacklistRepository.existsByToken(token)).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(1L, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenNoAuthHeader() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenTokenBlacklisted() throws Exception {
        String token = jwtUtil.generateAccessToken(1L, "test@example.com");

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(tokenBlacklistRepository.existsByToken(token)).thenReturn(true);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotSetAuthenticationWhenTokenInvalid() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid-token");
        when(tokenBlacklistRepository.existsByToken("invalid-token")).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
