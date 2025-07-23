package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.ApiResponse;
import com.aziz.ums_backend.dto.OtpRequest;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.service.RegistrationService;
import com.aziz.ums_backend.util.messages.ApiMessages;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/signup")
@RequiredArgsConstructor
public class RegistrationController {
    private final RegistrationService service;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> signupUser(@Valid @RequestBody RegisterRequest request) {
        service.signupUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(ApiMessages.VERIFICATION_CODE_SENT.getMessage()));
    }

    @PostMapping("/otp")
    public ResponseEntity<ApiResponse<String>> verifyUser(@RequestBody @Valid OtpRequest request) {
        service.verifyAndCreateUser(request);
        return ResponseEntity.ok(ApiResponse.success(ApiMessages.OTP_VERIFIED.getMessage()));
    }
}