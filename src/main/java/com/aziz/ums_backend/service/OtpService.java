package com.aziz.ums_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final RedisTemplate<String, String> redisTemplate;
    private final EmailService emailService;
    private static final Duration EXPIRATION = Duration.ofMinutes(10);

    public void sendOtpToEmail(String email) {
        String otp = generateOtp();
        String redisKey = "OTP:" + email;

        // Save to redis with expiration
        redisTemplate.opsForValue().set(redisKey, otp, EXPIRATION);

        emailService.sendVerificationEmail(email, otp);
    }

    public boolean verifyOtp(String email, String code) {
        String redisKey = "OTP:" + email;
        String storedOtp = redisTemplate.opsForValue().get(redisKey);

        if (storedOtp != null && storedOtp.equals(code)) {
            redisTemplate.delete(redisKey);
            return true;
        }

        return false;
    }

    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

//    public void saveOtp(String email, String token) {
//        redisTemplate.opsForValue().set(email, token, EXPIRATION);
//    }
//
//    public boolean isOtpValid(String email, String token) {
//        String savedToken = redisTemplate.opsForValue().get(email);
//        return token.equals(savedToken);
//    }
//
//    public void deleteOtp(String email) {
//        redisTemplate.delete(email);
//    }
}