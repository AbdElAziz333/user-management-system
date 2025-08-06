package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.WebConfig;
import com.aziz.ums_backend.util.EmailMessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final RedisTemplate<String, String> redisTemplate;
    private final EmailMessageSender emailMessageSender;
    private final WebConfig webConfig;

    private static final Duration TOKEN_EXPIRATION = Duration.ofMinutes(10);
    private static final String TOKEN_PREFIX = "TOKEN:";

    public void sendTokenToEmail(String email) {
        String token = generateRandomToken();
        String resetLink = String.format("%s/password-recovery/reset-password?token=%s&email=%s", webConfig.getAllowedOrigin(), token, email);

        redisTemplate.opsForValue().set(getTokenKey(email), token, TOKEN_EXPIRATION);
        emailMessageSender.sendForgetPasswordVerification(email, resetLink);
    }

    public boolean verifyToken(String email, String token) {
        String redisKey = getTokenKey(email);
        String storedToken = redisTemplate.opsForValue().get(redisKey);

        boolean isValid = storedToken != null && storedToken.equals(token);

        if (isValid) {
            redisTemplate.delete(redisKey);
        }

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
