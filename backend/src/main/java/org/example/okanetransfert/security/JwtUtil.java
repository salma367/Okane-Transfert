package org.example.okanetransfert.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.okanetransfert.enums.RoleUser;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtil {

    @Value("${jwt.secret}")
    private String jwtSecret;

    /*
     * Access token lifetime in minutes.
     * The access token should be short-lived because it cannot be easily revoked.
     * Example: 15 minutes.
     */
    @Value("${jwt.access-token-expiration-minutes:15}")
    private Long accessTokenExpirationMinutes;

    public String generateToken(String email, Long userId, RoleUser role) {
        Map<String, Object> claims = new HashMap<>();

        /*
         * Custom claims stored inside the JWT.
         * These values allow the backend and frontend to identify the user role and id.
         */
        claims.put("userId", userId);
        claims.put("role", role.name());

        Date now = new Date();

        /*
         * Convert minutes to milliseconds.
         */
        long expirationMs = accessTokenExpirationMinutes * 60 * 1000;

        Date expiration = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    public String getEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    public String getRoleFromToken(String token) {
        return getClaims(token).get("role", String.class);
    }

    public Long getUserIdFromToken(String token) {
        Object userId = getClaims(token).get("userId");

        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }

        if (userId instanceof Long) {
            return (Long) userId;
        }

        return Long.valueOf(userId.toString());
    }

    public boolean validateJwtToken(String token) {
        try {
            /*
             * If parsing succeeds, the token is valid:
             * - signature is correct
             * - expiration date is not passed
             */
            getClaims(token);
            return true;
        } catch (Exception exception) {
            /*
             * If the token is expired, malformed, or signed with a wrong key,
             * validation fails.
             */
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        /*
         * The secret must be Base64 encoded in application.properties.
         */
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}