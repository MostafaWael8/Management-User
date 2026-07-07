package com.my_company.keycloak.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

    private final SecretKey key;
    private final long jwtExpirationMs;
    private final JwtParser jwtParser;

    public JwtUtils(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration}") Duration jwtExpiration
    ) {
        this.jwtExpirationMs = jwtExpiration.toMillis();
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.jwtParser = Jwts.parser().verifyWith(key).build();
    }

    public String generateToken(String username, String role) {
        return generateToken(username, List.of(role));
    }

    public String generateToken(String username, String role, Collection<String> permissions) {
        return generateToken(username, List.of(role), permissions);
    }

    public String generateToken(String username, Collection<String> roles) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    public String generateToken(String username, Collection<String> roles, Collection<String> permissions) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .claim("permissions", permissions)
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    @SuppressWarnings("unchecked")
    public List<String> getPermissionsFromJwtToken(String token) {
        return extractAllClaims(token).get("permissions", List.class);
    }

    public String getUsernameFromJwtToken(String token) {
        return extractAllClaims(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public String getRoleFromJwtToken(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    public boolean validateJwtToken(String authToken) {
        try {
            jwtParser.parseSignedClaims(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return jwtParser.parseSignedClaims(token).getPayload();
    }
}