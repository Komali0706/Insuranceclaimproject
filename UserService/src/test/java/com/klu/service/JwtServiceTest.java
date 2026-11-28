
package com.klu.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

    private JwtService jwtService;

    private final String secret =
            "ChangeThisDemoSecretKeyToA32ByteMinimumKey123456";

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService, "secret", secret);

        ReflectionTestUtils.setField(
                jwtService, "expiration", 3600000L);
    }

    // Test 1: Generate JWT Token
    @Test
    void testGenerateToken() {

        String token = jwtService.generateToken(
                "test@gmail.com", "USER");

        assertThat(token).isNotBlank();
    }

    // Test 2: Extract Email
    @Test
    void testExtractEmail() {

        String token = jwtService.generateToken(
                "test@gmail.com", "USER");

        assertThat(jwtService.extractEmail(token))
                .isEqualTo("test@gmail.com");
    }

    // Test 3: Extract Role
    @Test
    void testExtractRole() {

        String token = jwtService.generateToken(
                "test@gmail.com", "ADMIN");

        assertThat(jwtService.extractRole(token))
                .isEqualTo("ADMIN");
    }

    // Test 4: Validate Correct Token
    @Test
    void testValidToken() {

        String token = jwtService.generateToken(
                "test@gmail.com", "USER");

        assertThat(jwtService.isTokenValid(
                token, "test@gmail.com")).isTrue();
    }

    // Test 5: Validate Wrong Email
    @Test
    void testTokenWithWrongEmail() {

        String token = jwtService.generateToken(
                "test@gmail.com", "USER");

        assertThat(jwtService.isTokenValid(
                token, "wrong@gmail.com")).isFalse();
    }

    // Test 6: Validate Invalid Token
    @Test
    void testInvalidToken() {

        assertThat(jwtService.isTokenValid(
                "invalid.token.value",
                "test@gmail.com")).isFalse();
    }

    // Test 7: Validate Expired Token
    @Test
    void testExpiredToken() {

        SecretKey key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));

        String expiredToken = Jwts.builder()
                .subject("test@gmail.com")
                .claim("role", "USER")
                .issuedAt(new Date(
                        System.currentTimeMillis() - 7200000))
                .expiration(new Date(
                        System.currentTimeMillis() - 3600000))
                .signWith(key)
                .compact();

        assertThat(jwtService.isTokenValid(
                expiredToken, "test@gmail.com")).isFalse();
    }
}
