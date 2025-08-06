package com.jo0oy.userservice.service;

import com.jo0oy.userservice.domain.User;
import com.jo0oy.userservice.exception.TokenValidationErrorException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@Slf4j
public class JWTService {

    @Value("${jwt.secret}")
    private String secretKey;

    private final long TOKEN_EXPIRATION_TIME = 1000 * 60 * 60; // Token expires in 1 hour


    public String generateToken(User user) {
        long currentTimeMillis = System.currentTimeMillis();

        return Jwts.builder()
            .subject(user.getEmail())
            .claim("id", user.getId())
            .claim("role", "USER")
            .issuedAt(new Date(currentTimeMillis))
            .expiration(new Date(currentTimeMillis + TOKEN_EXPIRATION_TIME))
            .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
            .compact();
    }

    public Claims validateToken(String token) {
        try {
            return parseJwtClaims(token);
        } catch (Exception e) {
            log.error("JWT token validation error : ", e );
            throw new TokenValidationErrorException(e.getMessage());
        }
    }

    public Claims parseJwtClaims(String token) {
        return Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String refreshToken(String token) {
        var claims = parseJwtClaims(token);
        long currentTimeMillis = System.currentTimeMillis();

        return Jwts.builder()
            .subject(claims.getSubject())
            .claims(claims)
            .issuedAt(new Date(currentTimeMillis))
            .expiration(new Date(currentTimeMillis + TOKEN_EXPIRATION_TIME))
            .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
            .compact();
    }
}
