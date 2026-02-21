package com.example.jwtauthproject;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j        // ← Lombok: Gives us "log" object for logging
@Component    // ← Spring: Marks this class as a bean to be managed by Spring container, i.e; create and manage
public class JwtTokenProvider {
    // Read from application.properties
    @Value("${app.jwtSecret:mySecretKeyForJWTTokenGenerationAndValidation12345}")
    private String jwtSecret;

    @Value("${app.jwtExpirationMs:86400000}")  // 24 hours by default
    private int jwtExpirationMs;

    /**
     * METHOD 1: GENERATE JWT TOKEN
     * Called when user successfully logs in
     */
    public String generateToken(String username) {
        return createToken(username);
    }

    private String createToken(String username) {
        Date now = new Date();   // Current time
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);
        // ↑ Current time + 24 hours = Expiry time
        log.warn("Generating JWT token for user: {}, now : {}, expires at: {}", username, now, expiryDate);

        // Convert secret string to a Key object
        SecretKey key = Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8)
        );
        // ↑ This is the secret used to sign the token

        // Build and return the JWT token
        return Jwts.builder()
                .setSubject(username)                      // WHO (username)
                .setIssuedAt(now)                         // WHEN (created)
                .setExpiration(expiryDate)                // WHEN (expires)
                .signWith(key, SignatureAlgorithm.HS512)  // HOW (signature)
                // ↑ Sign with our secret key using HS512 algorithm
                .compact(); // Convert to string (the actual token)
    }

    /**
     * Step 2: VALIDATE & EXTRACT USERNAME FROM TOKEN
     * This method is called when user makes a request with token
     * Decodes the token and gets the username from it
     */
    public String getUsernameFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(
                    jwtSecret.getBytes(StandardCharsets.UTF_8)
            );
            // Parse and verify the token
            return Jwts.parserBuilder()
                    .setSigningKey(key)   // Use same secret to verify
                    .build()
                    .parseClaimsJws(token) // Verify signature and parse
                    .getBody()
                    .getSubject();  // Get the subject (username)
        } catch (JwtException e) {
            log.error("Error extracting username from JWT: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Step 3: VERIFY IF TOKEN IS VALID
     * Checks if signature is correct
     * Checks if token is valid and not expired
     */
    public boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(
                    jwtSecret.getBytes(StandardCharsets.UTF_8)
            );
            // Try to parse the token. If it fails, it will throw an exception.
            Jwts.parserBuilder()
                    .setSigningKey(key) // Verify signature
                    .build()
                    .parseClaimsJws(token);

            return true;  // ✓ Token is valid
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
        } catch (SignatureException e) {
            log.warn("Invalid JWT signature: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        }
        return false;  // ✗ Token is invalid

    }
}
