package com.klu.springmvc.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.klu.springmvc.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {

    private final String key =
            "PrimeHavenSecretKeyForJWTAuthentication2026";

    public String generateJWT(User user) {

        SecretKey skey = Keys.hmacShaKeyFor(key.getBytes());

        Map<String, String> claim = new HashMap<>();

        claim.put("userId", String.valueOf(user.getId()));
        claim.put("username", user.getUsername());
        claim.put("role", user.getRole());

        return Jwts.builder()
                .claims(claim)
                .issuedAt(new Date())
                .setExpiration(
                    new Date(new Date().getTime() + 3600000)
                )
                .signWith(skey)
                .compact();
    }

    public Map<String, String> validateJWT(String token)
            throws Exception {

        SecretKey skey = Keys.hmacShaKeyFor(key.getBytes());

        Claims claim = Jwts.parser()
                .verifyWith(skey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claim == null ||
            claim.getExpiration().before(new Date())) {

            throw new Exception("Token Invalid");
        }

        Map<String, String> parsedJWT = new HashMap<>();

        parsedJWT.put(
                "userId",
                claim.get("userId").toString()
        );

        parsedJWT.put(
                "username",
                claim.get("username").toString()
        );

        parsedJWT.put(
                "role",
                claim.get("role").toString()
        );

        return parsedJWT;
    }
}