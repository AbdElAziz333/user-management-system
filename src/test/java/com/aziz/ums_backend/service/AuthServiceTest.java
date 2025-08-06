package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.JwtConfig;
import com.aziz.ums_backend.dto.LoginRequest;
import com.aziz.ums_backend.util.exceptions.InvalidCredentialsException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static com.aziz.ums_backend.TestDataUtility.createLoginRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @InjectMocks
    private AuthService service;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private JwtConfig jwtConfig;

    private HttpServletResponse httpResponse;

    @BeforeEach
    void setup() {
        httpResponse = mock(HttpServletResponse.class);
    }

    @Test
    void loginUser_shouldAddJwtCookieToResponse() {
        LoginRequest request = createLoginRequest();
        Authentication authentication = mock(Authentication.class);
        String generatedJwt = "mocked-jwt-object";

        when(authManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateToken(authentication)).thenReturn(generatedJwt);
        when(jwtConfig.getCookieName()).thenReturn("jwt");
        when(jwtConfig.getSecureCookie()).thenReturn(true);
        when(jwtConfig.getMaxAge()).thenReturn(36000L);

        ArgumentCaptor<String> cookieCaptor = ArgumentCaptor.forClass(String.class);
        doNothing().when(httpResponse).addHeader(eq(HttpHeaders.SET_COOKIE), cookieCaptor.capture());

        String result = service.loginUser(request, httpResponse);

        assertEquals(generatedJwt, result);
        verify(authManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(authentication);
        verify(httpResponse).addHeader(eq(HttpHeaders.SET_COOKIE), any());

        String setCookieHeader = cookieCaptor.getValue();
        assertTrue(setCookieHeader.contains("jwt=" + generatedJwt));
        assertTrue(setCookieHeader.contains("HttpOnly"));
        assertTrue(setCookieHeader.contains("Secure"));
    }

    @Test
    void loginUser_shouldThrowInvalidCredentialsException() {
        LoginRequest request = createLoginRequest();
        when(authManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class, () -> service.loginUser(request, httpResponse));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void logoutUser() {
        service.logoutUser(httpResponse);

        verify(jwtService).clearJwtCookie(httpResponse);
    }

}