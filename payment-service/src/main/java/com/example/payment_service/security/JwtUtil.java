package com.example.payment_service.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Component;


import javax.crypto.SecretKey;



@Component
public class JwtUtil {



    private static final String SECRET =
            "mysecretkeymysecretkeymysecretkeymysecretkey";



    private final SecretKey key =
            Keys.hmacShaKeyFor(SECRET.getBytes());



    public String extractUsername(String token) {


        Claims claims =
                Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();


        return claims.getSubject();
    }




    public boolean validateToken(String token) {


        try {

            extractUsername(token);

            return true;


        } catch (Exception e) {


            return false;
        }
    }
}