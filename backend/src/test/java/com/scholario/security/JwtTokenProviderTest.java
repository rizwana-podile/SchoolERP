package com.scholario.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    @Test
    void devProfileGeneratesEphemeralKeyAndValidatesTokens() {
        MockEnvironment env = new MockEnvironment().withProperty("dummy", "1");
        env.setActiveProfiles("dev");

        JwtTokenProvider provider = new JwtTokenProvider("", 60_000L, 120_000L, env);
        String jwt = provider.generateToken("principal@scholario.demo", 3L, 1L, "PRINCIPAL");

        assertTrue(provider.validate(jwt));
        assertEquals("principal@scholario.demo", provider.getEmail(jwt));
        assertFalse(provider.validate(jwt + "tampered"));
        assertFalse(provider.validate("not-a-jwt"));
    }

    @Test
    void mysqlProfileFailsFastWhenSecretIsBlankOrTooShort() {
        MockEnvironment mysqlEnv = new MockEnvironment();
        mysqlEnv.setActiveProfiles("mysql");

        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider("", 60_000L, 120_000L, mysqlEnv));

        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider("short-secret", 60_000L, 120_000L, mysqlEnv));
    }
}
