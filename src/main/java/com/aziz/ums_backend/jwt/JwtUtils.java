package com.aziz.ums_backend.jwt;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtils {
    // each character equals 4 bits
    // aziz = 16 bit ( 2 bytes)
    // 256bit = 32 byte

    private SecretKey secretKey;
    private static final long EXPIRATION_TIME_MS = 1000 * 60 * 60 * 10; // 10 Hours
    private JwtParser jwtParser;
    private final JwtConfig jwtConfig;

    @PostConstruct
    public void init() {
//        String secret = "azizazizazizazizazizazizazizaziz";
        secretKey = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());
        jwtParser = Jwts.parser().verifyWith(secretKey).build();
    }

    // Create a signed JWT with optional claims
    public String generateToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME_MS))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String getEmailFromJwt(String token) {
        return jwtParser
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateJwtToken(String token) {
        try {
            jwtParser.parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.info("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }
}