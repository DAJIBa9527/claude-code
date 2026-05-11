package com.sbpk.shop.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtConfig {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", username);
        claims.put("iat", new Date().getTime());
        claims.put("exp", new Date().getTime() + expiration);

        String header = Base64.getEncoder().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getEncoder().encodeToString(claims.toString().getBytes());

        String signature = Base64.getEncoder().encodeToString((header + "." + payload + secret).getBytes());

        return header + "." + payload + "." + signature;
    }

    public String generateToken(String username, Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>(extraClaims);
        claims.put("sub", username);
        claims.put("iat", new Date().getTime());
        claims.put("exp", new Date().getTime() + expiration);

        String header = Base64.getEncoder().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getEncoder().encodeToString(claims.toString().getBytes());

        String signature = Base64.getEncoder().encodeToString((header + "." + payload + secret).getBytes());

        return header + "." + payload + "." + signature;
    }

    public String getUsernameFromToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }

            String payload = new String(Base64.getDecoder().decode(parts[1]));
            return payload.split("sub=")[1].split(",")[0];
        } catch (Exception e) {
            log.warn("Error parsing token: {}", e.getMessage());
            return null;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return new Date(0);
            }

            String payload = new String(Base64.getDecoder().decode(parts[1]));
            long exp = Long.parseLong(payload.split("exp=")[1].split(",")[0]);
            return new Date(exp);
        } catch (Exception e) {
            log.warn("Error parsing expiration date: {}", e.getMessage());
            return new Date(0);
        }
    }

    public Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    public Boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }

            String payload = new String(Base64.getDecoder().decode(parts[1]));
            long exp = Long.parseLong(payload.split("exp=")[1].split(",")[0]);

            return exp > new Date().getTime();
        } catch (Exception e) {
            log.warn("Invalid token: {}", e.getMessage());
            return false;
        }
    }
}