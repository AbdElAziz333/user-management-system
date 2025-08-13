package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthService service;
    private final StringRedisTemplate redisTemplate;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(
            @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse response) {
        String jwt = service.loginUser(request, response);

        String clientIp = extractClientIp(httpRequest);
        String rateLimitKey = "rate_limit:" + request.getEmail() + ":" + clientIp;

        redisTemplate.delete(rateLimitKey);

        return ResponseEntity.ok(new AuthResponse("Login successful", jwt));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logoutUser(HttpServletResponse response) {
        service.logoutUser(response);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0];
        }

        return request.getRemoteAddr();
    }
}