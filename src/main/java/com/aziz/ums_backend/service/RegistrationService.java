package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.AuthProvider;
import com.aziz.ums_backend.util.EmailMessageSender;
import com.aziz.ums_backend.util.Role;
import com.aziz.ums_backend.util.UserMapper;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(10);
    private static final String OTP_PREFIX = "OTP:";
    private static final int OTP_LENGTH = 6;

    private final RedisTemplate<String, String> redisTemplate;
    private final EmailMessageSender emailMessageSender;
    private final PendingUserRepository pendingUserRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public void verifyAndCreateUser(String email, String code) {
        if (!verifyOtp(email, code)) {
            return;
        }

        Optional<PendingUser> pendingUserOptional = pendingUserRepository.findByEmail(email);

        if (pendingUserOptional.isEmpty()) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }

        User user = userMapper.pendingUserToUser(pendingUserOptional.get());
        user.setRole(Role.ROLE_USER);
        user.setAuthProvider(AuthProvider.LOCAL);
        userRepository.save(user);
        pendingUserRepository.deleteByEmail(email);

        emailMessageSender.sendEmailVerified(user.getEmail(), user.getFirstName());
    }

    public void sendOtpToEmail(String email) {
        String otp = generateOtp();
        String redisKey = getRedisKey(email);

        redisTemplate.opsForValue().set(redisKey, otp, OTP_EXPIRATION);
        emailMessageSender.sendEmailVerification(email, otp);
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
