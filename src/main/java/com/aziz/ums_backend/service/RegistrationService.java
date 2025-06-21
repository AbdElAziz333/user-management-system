package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(10);
    private static final String OTP_PREFIX = "OTP:";
    private static final int OTP_LENGTH = 6;

    private final RedisTemplate<String, String> redisTemplate;
    private final EmailService emailService;

    private final PendingUserRepository pendingUserRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public boolean verifyAndCreateUser(String email, String code) {
        // 1. Check code validity from Redis
        if (!verifyOtp(email, code)) {
            return false;
        }

        // 2. Fetch user data from MongoDB
        PendingUser pendingUser = pendingUserRepository.findByEmail(email)
                .orElse(null);
        if (pendingUser == null) {
            return false;
        }

        // Create a user and store in postgresql database
        User user = userMapper.pendingUserToUser(pendingUser);
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);
        pendingUserRepository.deleteByEmail(email);

        return true;
    }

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
