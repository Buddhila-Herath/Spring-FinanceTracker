package com.application.stringapp.service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class JWTService {

    private final SecretKey secretKey;

    public JWTService() {
        try {
            SecretKey k = KeyGenerator.getInstance("HmacSHA256").generateKey();
            secretKey = Keys.hmacShaKeyFor(k.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getJWTToken(String username, Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 15))
                .signWith(secretKey)
                .compact();
    }

    // newly Add this to your JWTService class
    public String getEmail(String token) {
        // Assuming the email is stored in the token with claim name "email"
        return (String) getFieldFromToken(token, "email");
    }

    // newly
    public String getusername(String token) {
        Claims data = getTokenData(token);

        if (data == null)
            return null;
        return data.getSubject();
    }

    public String getUserRole(String token) {
        Claims data = getTokenData(token);

        if (data == null)
            return null;
        return data.get("role", String.class);
    }

    public Object getFieldFromToken(String token, String key) {
        Claims data = getTokenData(token);

        if (data == null)
            return null;
        return data.get(key);
    }

    public Claims getTokenData(String token) {
        try {
            return Jwts
                    .parser()
                    .verifyWith(secretKey).build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (Exception e) {
            return null;
        }
    }

    public String extractJwtFromCookie(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    System.out.println("JWT Cookie Found: " + cookie.getValue()); // Debugging
                    return cookie.getValue();
                }
            }
        }
        System.out.println("JWT Cookie Not Found");
        return null;
    }
}
