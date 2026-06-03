package com.example.demo.jws_session17_bai2.security.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private static final String SECRET =
            "VGhpcy1pcy1hLWRlbW8tc2VjcmV0LWtleS10aGF0LW11c3QtYmUtcmVwbGFjZWQ=";

    @Test
    void validatesGeneratedTokenAgainstUserDetails() {
        JwtTokenProvider tokenProvider = new JwtTokenProvider(SECRET, 60_000);
        UserDetails userDetails = User.withUsername("inventory.staff")
                .password("{noop}unused")
                .authorities("INVENTORY_UPDATE")
                .build();

        String token = tokenProvider.generateToken(userDetails);

        assertEquals("inventory.staff", tokenProvider.getUsernameFromJWT(token));
        assertTrue(tokenProvider.validateToken(token, userDetails));
        assertFalse(tokenProvider.validateToken(token, null));
    }
}
