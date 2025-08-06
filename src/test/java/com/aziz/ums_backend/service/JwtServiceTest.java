package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.JwtConfig;
import com.aziz.ums_backend.model.User;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import static com.aziz.ums_backend.TestDataUtility.createUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    @InjectMocks
    private JwtService service;

    @Mock(strictness = Mock.Strictness.LENIENT)
    private JwtConfig jwtConfig;

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;
    private User user;

    @BeforeEach
    void setUp() {
        when(jwtConfig.getCookieName()).thenReturn("jwt");
        when(jwtConfig.getSecret()).thenReturn("azizazizazizazizazizazizazizaziz");
        when(jwtConfig.isSecure()).thenReturn(true);
        when(jwtConfig.getMaxAge()).thenReturn(36000000L);

        service.init();
        user = createUser();
    }

    @Test
    void generateToken_shouldGenerateJwtToken() {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(user.getEmail());

        String token = service.generateToken(authentication);

        assertNotNull(token);
        assertDoesNotThrow(() -> service.getEmailFromJwt(token));
        assertEquals(user.getEmail(), service.getEmailFromJwt(token));
    }

    @Test
    void getEmailFromJwt_shouldExtractEmailFromJwt() {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(user.getEmail());

        String token = service.generateToken(authentication);
        String email = service.getEmailFromJwt(token);

        assertEquals(user.getEmail(), email);
    }

    @Test
    void validateJwtToken_shouldReturnTrue() {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(user.getEmail());

        String token = service.generateToken(authentication);
        boolean result = service.validateJwtToken(token);

        assertTrue(result);
    }

    @Test
    void validateJwtToken_shouldThrowMalformedJwtException() {
        boolean result = service.validateJwtToken("invalid-token");

        assertFalse(result);
    }

    @Test
    void clearJwtCookie_shouldRemoveJwtHeader() {
        HttpServletResponse response = new MockHttpServletResponse();

        service.clearJwtCookie(response);

        String setCookieHeader = response.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookieHeader);
        assertTrue(setCookieHeader.contains("jwt="));
        assertTrue(setCookieHeader.contains("Max-Age="));
        assertTrue(setCookieHeader.contains("Secure"));
        assertTrue(setCookieHeader.contains("HttpOnly"));
    }

}