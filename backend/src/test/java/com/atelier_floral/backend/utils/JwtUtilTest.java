package com.atelier_floral.backend.utils;

import com.atelier_floral.backend.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(JwtUtil.class)
@TestPropertySource(properties = "token.secret=0123456789abcdef0123456789abcdef")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void injectsSecretAndUsesItToSignAndValidateTokens() {
        User user = User.builder().login("florist").build();
        String token = jwtUtil.generateToken(user);

        assertEquals("florist", Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor("0123456789abcdef0123456789abcdef".getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject());
        assertEquals("florist", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.validateToken(token, "florist"));
        assertFalse(jwtUtil.validateToken(token, "someone-else"));
    }
}
