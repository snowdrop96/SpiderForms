package com.spiderforms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expiration;

    private SecretKey getSigningKey() {
        // Implement logic to generate SecretKey from the secret string
        // For example, using Keys.hmacShaKeyFor(secret.getBytes())
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(UserDetails userDetails) {
        // Implement logic to generate JWT token using the username and signing key
        // For example, using Jwts.builder()
        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", userDetails.getAuthorities().iterator().next().getAuthority())
                .issuedAt(new Date(currentTime))
                .expiration(new Date(currentTime+expiration))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        // Implement logic to extract username from the JWT token
        // For example, using Jwts.parserBuilder()
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        // Implement logic to validate the JWT token
        // For example, checking if the username matches and if the token is not expired
        String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && extractAllClaims(token).getExpiration().after(new Date()));
    }

    private Claims extractAllClaims(String token) {
        // Implement logic to extract all claims from the JWT token
        // For example, using Jwts.parserBuilder()
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
