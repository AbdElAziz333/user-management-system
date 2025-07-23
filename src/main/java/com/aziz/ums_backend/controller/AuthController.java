package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthService service;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(new AuthResponse("Login successful", service.loginUser(request, response)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logoutUser(HttpServletResponse response) {
        service.logoutUser(response);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }
}