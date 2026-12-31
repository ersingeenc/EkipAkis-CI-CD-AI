package com.ekipakis.gateway.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    private SecretKey getKey() {

        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    public Claims getClaims(String token) {

        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {

        try {

            getClaims(token);

            return true;

        } catch (
                JwtException |
                IllegalArgumentException e
        ) {

            return false;
        }
    }

    public Long getUserId(String token) {

        Number userId =
                getClaims(token)
                        .get(
                                "userId",
                                Number.class
                        );

        return userId.longValue();
    }

    public String getEmail(String token) {

        return getClaims(token)
                .getSubject();
    }

    public String getRole(String token) {

        return getClaims(token)
                .get(
                        "role",
                        String.class
                );
    }
}