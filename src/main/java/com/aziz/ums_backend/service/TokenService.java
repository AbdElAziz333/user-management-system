package com.aziz.ums_backend.service;

import com.aziz.ums_backend.util.exceptions.InvalidTokenException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TokenService {
    private static final Duration TOKEN_EXPIRATION = Duration.ofMinutes(10);
    private static final String TOKEN_PREFIX = "TOKEN:";

    private final RedisTemplate<String, String> redisTemplate;
    private final EmailService emailService;

    @Value("${app.frontend-url}")
    private String host;

    public void sendTokenToEmail(String email, String firstName) {
        String token = generateRandomToken();
        String redisKey = getTokenKey(email);

        redisTemplate.opsForValue().set(redisKey, token, TOKEN_EXPIRATION);

        String resetLink = String.format("%s/auth/reset-password?token=%s&email=%s", host, token, email);
        emailService.sendForgetPasswordVerification(email, firstName, resetLink);
    }

    public boolean verifyToken(String email, String token) {
        String redisKey = getTokenKey(email);
        String storedToken = redisTemplate.opsForValue().get(redisKey);

        boolean isValid = storedToken != null && storedToken.equals(token);

        if (storedToken == null || !storedToken.equals(token)) {
            throw new InvalidTokenException("Invalid or expired token");
        }

        redisTemplate.delete(redisKey);
        return isValid;
    }

    private String generateRandomToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String getTokenKey(String email) {
        return TOKEN_PREFIX + email;
    }
}