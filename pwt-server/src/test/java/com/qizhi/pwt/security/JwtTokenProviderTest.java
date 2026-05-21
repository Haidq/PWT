package com.qizhi.pwt.security;

import com.qizhi.pwt.common.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        String base64Secret = "bXktc2VjcmV0LWtleS1mb3Itand0LXNpZ25pbmctbWluaW11bS0zMi1jaGFycy1sb25n";
        tokenProvider = new JwtTokenProvider(base64Secret, 86400000);
    }

    @Test
    void generateAndParseToken_shouldReturnCorrectClaims() {
        String token = tokenProvider.generateToken(1L, "admin", Role.ADMIN);

        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));
        assertEquals(1L, tokenProvider.getUserIdFromToken(token));
        assertEquals("admin", tokenProvider.getUsernameFromToken(token));
        assertEquals("ADMIN", tokenProvider.getRoleFromToken(token));
    }

    @Test
    void tokenWithExpiredExpiry_shouldBeInvalid() {
        JwtTokenProvider shortLived = new JwtTokenProvider(
                "bXktc2VjcmV0LWtleS1mb3Itand0LXNpZ25pbmctbWluaW11bS0zMi1jaGFycy1sb25n",
                -86400000);

        String token = shortLived.generateToken(1L, "admin", Role.ADMIN);
        assertFalse(shortLived.validateToken(token));
    }

    @Test
    void invalidToken_shouldBeRejected() {
        assertFalse(tokenProvider.validateToken("invalid.jwt.token"));
    }

    @Test
    void tokenWithWrongSignature_shouldBeRejected() {
        String base64Secret = "YnV0LXRoZS1zZWNyZXQtaXMtZGlmZmVyZW50LW5vdy1hbmQtdGhhdC1pcy1vay10b28=";
        JwtTokenProvider otherProvider = new JwtTokenProvider(base64Secret, 86400000);

        String token = otherProvider.generateToken(1L, "admin", Role.ADMIN);
        assertFalse(tokenProvider.validateToken(token));
    }

    @Test
    void generateTokenForDifferentRoles_shouldSucceed() {
        String token = tokenProvider.generateToken(2L, "pmuser", Role.PM);
        assertTrue(tokenProvider.validateToken(token));
        assertEquals("pmuser", tokenProvider.getUsernameFromToken(token));
        assertEquals("PM", tokenProvider.getRoleFromToken(token));
    }
}
