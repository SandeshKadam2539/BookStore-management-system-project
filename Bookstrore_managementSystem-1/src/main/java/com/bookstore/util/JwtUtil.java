package com.bookstore.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final String SECRET_KEY = "mysecretkey12345678901234567890"; // कमीत कमी 32 chars

    private final long EXPIRATION_TIME = 1000 * 60 * 60 * 10; // 10 तास

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // ✅ Token Generate
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token, String username) {
        String usernameFromToken = extractUsername(token);
        boolean notExpired = !isTokenExpired(token);
        
        System.out.println("Username in token: " + usernameFromToken);
        System.out.println("Username from DB: " + username);
        System.out.println("Token expired? " + !notExpired);

        return (usernameFromToken.equals(username) && notExpired);
    }


    // ✅ Username मिळवा
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ Expiration तपासा
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // ✅ Token मधून सगळे claims मिळवा
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
