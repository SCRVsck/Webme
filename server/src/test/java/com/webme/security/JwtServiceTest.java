package com.webme.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import io.jsonwebtoken.ExpiredJwtException;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // 32-byte key encoded as Base64
    private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
            "12345678901234567890123456789012".getBytes());
    private static final long EXPIRATION_SECONDS = 3600; // 1 hour

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, EXPIRATION_SECONDS);
    }

    @Test
    void generateToken_producesNonEmptyString() {
        String token = jwtService.generateToken("testuser", "USER");
        assertNotNull(token);
        assertFalse(token.isEmpty());
        // JWT tokens have 3 parts separated by dots
        assertEquals(3, token.split("\\.").length, "JWT should have 3 dot-separated parts");
    }

    @Test
    void extractSubject_returnsOriginalSubject() {
        String subject = "alice@example.com";
        String token = jwtService.generateToken(subject, "USER");

        String extracted = jwtService.extractSubject(token);

        assertEquals(subject, extracted);
    }

    @Test
    void extractRole_returnsAssignedRole() {
        String token = jwtService.generateToken("bob", "ADMIN");

        String role = jwtService.extractRole(token);

        assertEquals("ADMIN", role);
    }

    @Test
    void extractRole_returnsUserRole() {
        String token = jwtService.generateToken("charlie", "USER");

        String role = jwtService.extractRole(token);

        assertEquals("USER", role);
    }

    @Test
    void isTokenExpired_returnsFalseForFreshToken() {
        String token = jwtService.generateToken("dave", "USER");

        assertFalse(jwtService.isTokenExpired(token),
                "A freshly generated token should not be expired");
    }

    @Test
    void isTokenExpired_throwsForExpiredToken() {
        // jjwt 0.12.x throws ExpiredJwtException when parsing expired tokens
        JwtService shortLivedService = new JwtService(TEST_SECRET, 0);
        String token = shortLivedService.generateToken("eve", "USER");

        try {
            Thread.sleep(1100);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }

        assertThrows(ExpiredJwtException.class,
                () -> shortLivedService.isTokenExpired(token),
                "An expired token should throw ExpiredJwtException when parsed");
    }

    @Test
    void extractSubject_throwsForInvalidToken() {
        assertThrows(Exception.class, () -> jwtService.extractSubject("not.a.valid.jwt.token"));
    }

    @Test
    void extractSubject_throwsForTamperedToken() {
        String token = jwtService.generateToken("frank", "USER");
        // Tamper with the payload section
        String[] parts = token.split("\\.");
        parts[1] = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"hacker\"}".getBytes());
        String tampered = String.join(".", parts);

        assertThrows(Exception.class, () -> jwtService.extractSubject(tampered));
    }

    @Test
    void extractSubject_throwsForEmptyToken() {
        assertThrows(Exception.class, () -> jwtService.extractSubject(""));
    }

    @Test
    void extractRole_throwsForNullToken() {
        assertThrows(Exception.class, () -> jwtService.extractRole(null));
    }

    @Test
    void differentSubjects_produceDifferentTokens() {
        String token1 = jwtService.generateToken("user1", "USER");
        String token2 = jwtService.generateToken("user2", "USER");

        assertNotEquals(token1, token2, "Tokens for different subjects should differ");
    }

    @Test
    void sameSubject_producesDifferentTokensDueToIssuedAt() throws InterruptedException {
        String token1 = jwtService.generateToken("sameuser", "USER");
        Thread.sleep(1100); // ensure different issuedAt second
        String token2 = jwtService.generateToken("sameuser", "USER");

        // Tokens may differ due to issued-at timestamp
        assertNotEquals(token1, token2,
                "Tokens generated at different times should differ");
    }

    @Test
    void constructor_withPlainTextSecret_hashesItViaSha256() {
        // A plain text secret (not valid Base64 for 16/24/32 bytes) should still work
        // because the constructor falls back to SHA-256 hashing
        JwtService plainTextService = new JwtService("my-plain-text-secret-key-for-jwt!", EXPIRATION_SECONDS);

        String token = plainTextService.generateToken("test", "USER");
        assertNotNull(token);
        assertEquals("test", plainTextService.extractSubject(token));
    }

    @Test
    void constructor_withShortBase64Key_fallsBackToSha256() {
        // A Base64 string that decodes to fewer than 16 bytes should trigger SHA-256 fallback
        String shortKey = Base64.getEncoder().encodeToString("short".getBytes());
        JwtService service = new JwtService(shortKey, EXPIRATION_SECONDS);

        String token = service.generateToken("user", "USER");
        assertNotNull(token);
        assertEquals("user", service.extractSubject(token));
    }
}
