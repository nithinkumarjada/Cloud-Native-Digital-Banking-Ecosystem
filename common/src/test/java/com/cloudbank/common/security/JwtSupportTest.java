package com.cloudbank.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtSupportTest {
    @Test
    void createsAndVerifiesSignedToken() {
        String token = JwtSupport.createToken("customer@cloudbank.dev", "CUSTOMER", "secret", 60);

        var claims = JwtSupport.verify(token, "secret");

        assertTrue(claims.isPresent());
        assertEquals("customer@cloudbank.dev", claims.get().get("sub"));
        assertEquals("CUSTOMER", claims.get().get("role"));
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        String token = JwtSupport.createToken("admin@cloudbank.dev", "ADMIN", "secret", 60);

        assertTrue(JwtSupport.verify(token, "wrong-secret").isEmpty());
    }
}
