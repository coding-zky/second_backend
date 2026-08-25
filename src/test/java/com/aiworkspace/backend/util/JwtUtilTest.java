package com.aiworkspace.backend.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(
                "test-secret-key-for-unit-tests-only-must-be-at-least-256-bits-long-key",
                86400000,
                604800000
        );
    }

    @Test
    void shouldGenerateAndParseAccessToken() {
        String token = jwtUtil.generateAccessToken(1L, "test@example.com");

        assertNotNull(token);
        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals(1L, jwtUtil.getUserIdFromToken(token));
        assertEquals("test@example.com", jwtUtil.getEmailFromToken(token));
    }

    @Test
    void shouldGenerateAndParseRefreshToken() {
        String token = jwtUtil.generateRefreshToken(1L, "test@example.com");

        assertNotNull(token);
        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals(1L, jwtUtil.getUserIdFromToken(token));
    }

    @Test
    void shouldReturnFalseForInvalidToken() {
        assertFalse(jwtUtil.isTokenValid("invalid-token"));
        assertFalse(jwtUtil.isTokenValid(""));
        assertFalse(jwtUtil.isTokenValid(null));
    }

    @Test
    void shouldReturnFalseForTamperedToken() {
        String token = jwtUtil.generateAccessToken(1L, "test@example.com");
        String tampered = token + "tampered";

        assertFalse(jwtUtil.isTokenValid(tampered));
    }

    @Test
    void shouldReturnCorrectExpirationValues() {
        assertEquals(86400000, jwtUtil.getAccessTokenExpiration());
        assertEquals(604800000, jwtUtil.getRefreshTokenExpiration());
    }
}
