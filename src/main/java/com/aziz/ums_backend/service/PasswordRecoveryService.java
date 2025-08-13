package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.ResetPasswordRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.exceptions.InvalidTokenException;
import com.aziz.ums_backend.util.messages.ApiMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final CommonService commonService;
    private final TokenService tokenService;

    public void forgetPassword(String email) {
        tokenService.sendTokenToEmail(commonService.fetchUserByEmail(email).getEmail());
    }

    public void verifyAndResetPassword(ResetPasswordRequest request) {
        String email = request.getEmail();
        String token = request.getToken();
        String newPassword = request.getNewPassword();

        if (!tokenService.verifyToken(email, token)) {
            throw new InvalidTokenException(ApiMessages.INVALID_TOKEN.getMessage());
        }

        User user = commonService.fetchUserByEmail(email);
        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);
    }
}