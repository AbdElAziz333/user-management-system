package com.aziz.ums_backend.service;

import com.aziz.ums_backend.config.JwtConfig;
import com.aziz.ums_backend.dto.LoginRequest;
import com.aziz.ums_backend.util.exceptions.InvalidCredentialsException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;

    public String loginUser(LoginRequest request, HttpServletResponse response) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtService.generateToken(authentication);
            addJwtCookieToResponse(jwt, response);

            return jwt;
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }

    public void logoutUser(HttpServletResponse response) {
        jwtService.clearJwtCookie(response);
    }

    private void addJwtCookieToResponse(String jwt, HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(jwtConfig.getCookieName(), jwt)
                .httpOnly(true)
                .secure(jwtConfig.getSecureCookie())
                .path("/")
                .maxAge(Duration.ofSeconds(jwtConfig.getMaxAge()))
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}