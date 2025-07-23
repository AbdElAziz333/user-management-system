package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.WebConfig;
import com.aziz.ums_backend.dto.ResetPasswordRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.EmailMessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final EmailMessageSender emailMessageSender;
    private final WebConfig webConfig;
    private final CommonService commonService;

    private static final Duration TOKEN_EXPIRATION = Duration.ofMinutes(10);
    private static final String TOKEN_PREFIX = "TOKEN:";

    public void forgetPassword(String email) {
        User user = commonService.fetchUserByEmail(email);
        sendTokenToEmail(email, user.getFirstName());
    }

    public void verifyAndResetPassword(ResetPasswordRequest request) {
        String email = request.getEmail();
        String token = request.getToken();
        String newPassword = request.getNewPassword();

        if (!verifyToken(email, token)) {
            return;
        }

        User user = commonService.fetchUserByEmail(email);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void sendTokenToEmail(String email, String firstName) {
        String token = generateRandomToken();
        String redisKey = getTokenKey(email);

        redisTemplate.opsForValue().set(redisKey, token, TOKEN_EXPIRATION);

        String resetLink = String.format("%s/password-recovery/reset-password?token=%s&email=%s", webConfig.allowedOrigin, token, email);
        emailMessageSender.sendForgetPasswordVerification(email, firstName, resetLink);
    }

    public boolean verifyToken(String email, String token) {
        String redisKey = getTokenKey(email);
        String storedToken = redisTemplate.opsForValue().get(redisKey);

        boolean isValid = storedToken != null && storedToken.equals(token);

        if (!isValid) {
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