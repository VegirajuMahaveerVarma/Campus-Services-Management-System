package com.campus.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;

@Service
public class JwtService {
    private static final String DEVELOPMENT_SECRET = "change-this-development-secret-to-a-long-random-value";

    private final SecretKey key;
    private final long expiration;

    public JwtService(
            @Value("${app.jwt.secret:" + DEVELOPMENT_SECRET + "}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expiration,
            Environment environment
    ) {
        boolean production = Arrays.asList(environment.getActiveProfiles()).contains("prod");
        if (production && (DEVELOPMENT_SECRET.equals(secret) || secret.length() < 32)) {
            throw new IllegalStateException("Set a unique JWT_SECRET of at least 32 characters for production.");
        }
        if (secret.length() < 32) {
            throw new IllegalArgumentException("JWT secret must contain at least 32 characters");
        }
        if (expiration <= 0) {
            throw new IllegalArgumentException("JWT expiration must be a positive number of milliseconds");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generate(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public String email(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean valid(String token) {
        try {
            email(token);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}
