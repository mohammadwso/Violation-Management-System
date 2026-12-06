package com.example.violationmanagementsystem.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JWTService {

    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLE = "role";

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration-ms:3600000}")
    private long expirationMs;

    public String generateToken(AppUserDetails appUserDetails) {
        Date now = new Date();

        return Jwts.builder()
                .subject(appUserDetails.getId().toString())
                .claim(CLAIM_USERNAME, appUserDetails.getUsername())
                .claim(CLAIM_ROLE, appUserDetails.getRoleCode())
                .issuer("VMS")
                .audience().add("VMS").and()
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(getKey())
                .compact();
    }

    /**
     * Parses the token once and builds the request principal from its claims.
     * parseSignedClaims checks the signature, expiry, issuer and audience, and throws a
     * JwtException if any of them fail, so no separate validation step is needed.
     */
    public AuthUser parseAuthUser(String token) {
        Claims claims = extractAllClaims(token);
        return new AuthUser(
                Long.valueOf(claims.getSubject()),
                claims.get(CLAIM_USERNAME, String.class),
                claims.get(CLAIM_ROLE, String.class)
        );
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .requireIssuer("VMS")
                .requireAudience("VMS")
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
