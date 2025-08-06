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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static com.aziz.ums_backend.TestDataUtility.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @InjectMocks
    RegistrationService service;

    @Mock
    private EmailMessageSender emailMessageSender;

    @Mock
    private PendingUserRepository pendingUserRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private OtpService otpService;

    @Mock
    private PasswordEncoder encoder;

    private RegisterRequest registerRequest;
    private PendingUser pendingUser;
    private OtpRequest otpRequest;
    private User user;

    @BeforeEach
    void setup() {
        registerRequest = createRegisterRequest();
        pendingUser = createPendingUser();
        otpRequest = createOtpRequest();
        user = createUser();
    }

    @Test
    void signupUser_shouldSaveUserAndSendOtpToEmail() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userMapper.registerRequestToPendingUser(registerRequest)).thenReturn(pendingUser);
        when(encoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");

        service.signupUser(registerRequest);

        verify(pendingUserRepository, times(1)).save(pendingUser);
        verify(otpService, times(1)).sendOtpToEmail(pendingUser.getEmail());
    }

    @Test
    void signupUser_shouldThrowEmailInUseException() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(EmailInUseException.class, () -> service.signupUser(registerRequest));

        verify(pendingUserRepository, times(0)).save(pendingUser);
        verify(otpService, times(0)).sendOtpToEmail(pendingUser.getEmail());
    }

    @Test
    void verifyAndCreateUser_shouldSendEmailVerified() {
        when(otpService.verifyOtp(otpRequest.getEmail(), otpRequest.getOtp())).thenReturn(true);
        when(pendingUserRepository.findByEmail(otpRequest.getEmail())).thenReturn(Optional.of(pendingUser));
        when(userMapper.pendingUserToUser(pendingUser)).thenReturn(user);

        service.verifyAndCreateUser(otpRequest);

        verify(userRepository, times(1)).save(user);
        verify(pendingUserRepository, times(1)).deleteByEmail(user.getEmail());
        verify(emailMessageSender, times(1)).sendEmailVerified(user.getEmail(), user.getFirstName());
    }

    @Test
    void verifyAndCreateUser_shouldThrowInvalidOtpException() {
        when(otpService.verifyOtp(otpRequest.getEmail(), otpRequest.getOtp())).thenReturn(false);

        assertThrows(InvalidOtpException.class, () -> service.verifyAndCreateUser(otpRequest));

        verify(userRepository, times(0)).save(user);
        verify(pendingUserRepository, times(0)).deleteByEmail(user.getEmail());
        verify(emailMessageSender, times(0)).sendEmailVerified(user.getEmail(), user.getFirstName());
    }
}