package com.airline.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    // 256-bit base64-encoded secret
    private final String testSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long expirationMs = 60000; // 1 minute

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(testSecret, expirationMs, "test-issuer");
    }

    @Test
    @DisplayName("Should successfully generate, extract subject, and validate token")
    void testTokenGenerationAndValidation() {
        String email = "pilot@airline.com";
        Long userId = 42L;
        List<String> roles = List.of("ROLE_FLIGHT_OPS_MANAGER");

        String token = tokenProvider.generateTokenFromEmail(email, userId, roles);

        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));
        assertEquals(email, tokenProvider.getEmailFromToken(token));
        assertEquals(userId, tokenProvider.getUserIdFromToken(token));
    }

    @Test
    @DisplayName("Should fail validation for tampered or invalid token")
    void testInvalidTokenValidation() {
        String invalidToken = "eyJhbGciOiJIUzI1NiJ9.invalidPayload.invalidSignature";
        assertFalse(tokenProvider.validateToken(invalidToken));
    }

    @Test
    @DisplayName("Should fail validation for expired token")
    void testExpiredTokenValidation() throws InterruptedException {
        // Instantiate provider with 1 millisecond expiration
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider(testSecret, 1, "test-issuer");
        String token = shortLivedProvider.generateTokenFromEmail("expired@airline.com", 1L, List.of("ROLE_CUSTOMER"));

        Thread.sleep(10); // Wait for token to expire

        assertFalse(shortLivedProvider.validateToken(token));
    }
}
