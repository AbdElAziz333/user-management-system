package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.WebConfig;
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
class TokenServiceTest {
    @InjectMocks
    private TokenService service;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private EmailMessageSender emailMessageSender;

    @Mock
    private WebConfig webConfig;

    private final String email = "mohamedahmed123@example.com";
    private final String redisKey = "TOKEN:" + email;

    @BeforeEach
    void setup() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void sendTokenToEmail_shouldSendForgetPasswordVerification() {
        when(webConfig.getAllowedOrigin()).thenReturn("http://localhost:3000");

        service.sendTokenToEmail(email);

        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations).set(eq(redisKey), tokenCaptor.capture(), eq(Duration.ofMinutes(10)));

        String capturedToken = tokenCaptor.getValue();
        assertNotNull(capturedToken);

        String expectedLink = String.format("http://localhost:3000/password-recovery/reset-password?token=%s&email=%s", capturedToken, email);
        verify(emailMessageSender).sendForgetPasswordVerification(email, expectedLink);
    }

    @Test
    void verifyToken_shouldReturnTrueWhenTokenIsValid() {
        String token = "valid-token";

        when(valueOperations.get(redisKey)).thenReturn(token);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        boolean result = service.verifyToken(email, token);

        assertTrue(result);
        verify(redisTemplate, times(1)).delete(redisKey);
    }

    @Test
    void verifyToken_shouldReturnFalseWhenTokenIsInvalid() {
        when(valueOperations.get(redisKey)).thenReturn("valid-token");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        boolean result = service.verifyToken(email, "random-token");

        assertFalse(result);
        verify(redisTemplate, never()).delete(redisKey);
    }

    @Test
    void verifyToken_shouldReturnFalseWhenTokenIsNull() {
        when(valueOperations.get(redisKey)).thenReturn(null);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        boolean result = service.verifyToken(email, "random-token");

        assertFalse(result);
        verify(redisTemplate, never()).delete(redisKey);
    }

}