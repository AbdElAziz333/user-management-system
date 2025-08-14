package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.OtpRequest;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.EmailMessageSender;
import com.aziz.ums_backend.util.UserMapper;
import com.aziz.ums_backend.util.exceptions.EmailInUseException;
import com.aziz.ums_backend.util.exceptions.InvalidOtpException;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import com.aziz.ums_backend.util.messages.ApiMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final EmailMessageSender emailMessageSender;
    private final PendingUserRepository pendingUserRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final OtpService otpService;
    private final PasswordEncoder encoder;

    public void signupUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new EmailInUseException(ApiMessages.EMAIL_IN_USE.getMessage());
        }

        registerRequest.setPassword(encoder.encode(registerRequest.getPassword()));
        PendingUser user = userMapper.registerRequestToPendingUser(registerRequest);

        pendingUserRepository.save(user);
        otpService.sendOtpToEmail(user.getEmail());
    }

    public void verifyAndCreateUser(OtpRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp();

        if (!otpService.verifyOtp(email, otp)) {
            throw new InvalidOtpException(ApiMessages.INVALID_OTP.getMessage());
        }

        PendingUser pendingUser = pendingUserRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User user = userMapper.pendingUserToUser(pendingUser);
        userRepository.save(user);
        pendingUserRepository.deleteByEmail(user.getEmail());
        emailMessageSender.sendEmailVerified(user.getEmail(), user.getFirstName());
    }
}