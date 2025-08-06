package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.ResetPasswordRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.exceptions.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static com.aziz.ums_backend.TestDataUtility.createResetPasswordRequest;
import static com.aziz.ums_backend.TestDataUtility.createUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordRecoveryServiceTest {
    @InjectMocks
    PasswordRecoveryService service;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private CommonService commonService;

    @Mock
    private TokenService tokenService;

    private User user;

    @BeforeEach
    void setup() {
        user = createUser();
    }

    @Test
    void forgetPassword_shouldSendTokenToEmail() {
        when(commonService.fetchUserByEmail(user.getEmail())).thenReturn(user);

        service.forgetPassword(user.getEmail());

        verify(tokenService).sendTokenToEmail(user.getEmail());
    }

    @Test
    void verifyAndResetPassword_shouldResetPassword() {
        ResetPasswordRequest request = createResetPasswordRequest();
        String encodedPassword = "encodedPassword";

        when(tokenService.verifyToken(request.getEmail(), request.getToken())).thenReturn(true);
        when(commonService.fetchUserByEmail(request.getEmail())).thenReturn(user);
        when(encoder.encode(request.getNewPassword())).thenReturn(encodedPassword);

        service.verifyAndResetPassword(request);

        assertEquals(encodedPassword, user.getPassword());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void verifyAndResetPassword_shouldThrowInvalidTokenException() {
        ResetPasswordRequest request = createResetPasswordRequest();

        when(tokenService.verifyToken(request.getEmail(), request.getToken())).thenReturn(false);

        assertThrows(InvalidTokenException.class, () -> service.verifyAndResetPassword(request));

        verify(userRepository, times(0)).save(user);
    }
}