package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserVerificationService {
    private final OtpService otpService;
    private final PendingUserRepository pendingUserRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public boolean verifyAndCreateUser(String email, String code) {
        // 1. Check code validity from Redis
        if (!otpService.verifyOtp(email, code)) {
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
}