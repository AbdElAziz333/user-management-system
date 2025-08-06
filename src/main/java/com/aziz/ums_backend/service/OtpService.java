package com.aziz.ums_backend.service;

import com.aziz.ums_backend.util.EmailMessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final RedisTemplate<String, String> redisTemplate;
    private final EmailMessageSender emailMessageSender;

    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(10);
    private static final String OTP_PREFIX = "OTP:";
    private static final int OTP_LENGTH = 6;

    public void sendOtpToEmail(String email) {
        String otp = generateOtp();
        redisTemplate.opsForValue().set(getRedisKey(email), otp, OTP_EXPIRATION);
        emailMessageSender.sendEmailVerification(email, otp);
    }

    public boolean verifyOtp(String email, String otp) {
        String redisKey = getRedisKey(email);
        String storedOtp = redisTemplate.opsForValue().get(redisKey);

        boolean isValid = storedOtp != null && storedOtp.equals(otp);

        if (isValid) {
            redisTemplate.delete(redisKey);
        }

        return isValid;
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        return random.ints(OTP_LENGTH, 0, 10)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining());
//        StringBuilder otp = new StringBuilder();
//
//        for (int i = 0; i < OTP_LENGTH; i++) {
//            otp.append(random.nextInt(10));
//        }
//
//        return otp.toString();
    }

    private String getRedisKey(String email) {
        return OTP_PREFIX + email;
    }
}