package com.scholario.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private final SecretKey key;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(
            @Value("${app.jwt.secret:}") String secret,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs,
            Environment env) {
        boolean prodProfile = Arrays.asList(env.getActiveProfiles()).contains("mysql");
        if (secret == null || secret.isBlank()) {
            if (prodProfile) {
                throw new IllegalStateException("JWT_SECRET environment variable must be configured for production/mysql profile");
            }
            // Generate ephemeral cryptographically random HS256 key for local dev/test
            this.key = Jwts.SIG.HS256.key().build();
        } else {
            byte[] b = secret.getBytes(StandardCharsets.UTF_8);
            if (b.length < 32) {
                if (prodProfile) {
                    throw new IllegalStateException("JWT_SECRET must be at least 32 bytes for HS256");
                }
                b = Arrays.copyOf(b, 32);
            }
            this.key = Keys.hmacShaKeyFor(b);
        }
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateToken(String email, Long uid, Long schoolId, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)
                .claim("uid", uid)
                .claim("schoolId", schoolId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessExpirationMs))
                .signWith(key)
                .compact();
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }

    public String getEmail(String token) {
        return parse(token).getSubject();
    }

    public boolean validate(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
