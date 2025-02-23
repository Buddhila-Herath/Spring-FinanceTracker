package com.application.stringapp.service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Date;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {

    private final SecretKey secretKey;
    
    public JWTService(){
        try {
            SecretKey k=KeyGenerator.getInstance("HmacSHA256").generateKey();
            secretKey  = Keys.hmacShaKeyFor(k.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getJWTToken(){
        return Jwts.builder()
        .subject("buddhila")
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis()+1000*60*15))
        .signWith(secretKey)
        .compact();
    }

    public String getusername(String token){
        try{
        return Jwts
        .parser()
        .verifyWith(secretKey).build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
    }catch(Exception e){
        return "Invalid Token";
    }
}
}
