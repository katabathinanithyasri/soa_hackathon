
package com.klu.springmvc.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {

    private final String key =
            "PrimeHavenSecretKeyForJWTAuthentication2026";

    public Map<String, String> validateJWT(String token) throws Exception {

        SecretKey skey = Keys.hmacShaKeyFor(key.getBytes());

        Claims claim = Jwts.parser()
                .verifyWith(skey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claim == null ||
                claim.getExpiration().before(new Date())) {
            throw new Exception("Invalid token");
        }

        Map<String, String> result = new HashMap<>();

        result.put("userId", claim.get("userId").toString());
        result.put("username", claim.get("username").toString());
        result.put("role", claim.get("role").toString());

        return result;
    }
}
