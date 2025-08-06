package com.aziz.ums_backend.service;

import com.aziz.ums_backend.util.EmailMessageSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {
    @InjectMocks
    private OtpService service;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private EmailMessageSender emailMessageSender;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private final String email = "mohamedahmed123@gmail.com";
    private final String redisKey = "OTP:" + email;

    @BeforeEach
    void setup() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void sendOtpToEmail_shouldSendOtpToEmail() {
        service.sendOtpToEmail(email);
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations).set(eq(redisKey), otpCaptor.capture(), eq(Duration.ofMinutes(10)));

        String capturedOtp = otpCaptor.getValue();
        assertNotNull(capturedOtp);
        assertEquals(6, capturedOtp.length());

        verify(emailMessageSender).sendEmailVerification(eq(email), eq(capturedOtp));
    }

    @Test
    void verifyOtp_shouldReturnTrueWhenOtpIsValid() {
        String otp = "123456";

        when(redisTemplate.opsForValue().get(redisKey)).thenReturn(otp);

        boolean result = service.verifyOtp(email, otp);

        assertTrue(result);
        verify(redisTemplate, times(1)).delete(redisKey);
    }

    @Test
    void verifyOtp_shouldReturnFalseWhenOtpIsInvalid() {
        when(redisTemplate.opsForValue().get(redisKey)).thenReturn("123456");

        boolean result = service.verifyOtp(email, "654321");

        assertFalse(result);
        verify(redisTemplate, never()).delete(redisKey);
    }

    @Test
    void verifyOtp_shouldReturnFalseWhenOtpIsNull() {
        when(redisTemplate.opsForValue().get(redisKey)).thenReturn(null);

        boolean result = service.verifyOtp(email, "123456");

        assertFalse(result);
        verify(redisTemplate, never()).delete(redisKey);
    }
}