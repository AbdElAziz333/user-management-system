package com.aziz.ums_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class OtpService {
    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(10);
    private static final String OTP_PREFIX = "OTP:";
    private static final int OTP_LENGTH = 6;

    private final RedisTemplate<String, String> redisTemplate;
    private final EmailService emailService;

    public void sendOtpToEmail(String email) {
        String otp = generateOtp();
        String redisKey = getRedisKey(email);

        redisTemplate.opsForValue().set(redisKey, otp, OTP_EXPIRATION);
        emailService.sendEmailVerification(email, otp);
    }

    public boolean verifyOtp(String email, String code) {
        String redisKey = getRedisKey(email);
        String storedOtp = redisTemplate.opsForValue().get(redisKey);

        boolean isValid = storedOtp != null && storedOtp.equals(code);

        if (isValid) {
            redisTemplate.delete(redisKey);
        }

        return isValid;
    }

    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder otp = new StringBuilder();

        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }

        return otp.toString();
    }

    private String getRedisKey(String email) {
        return OTP_PREFIX + email;
    }
}