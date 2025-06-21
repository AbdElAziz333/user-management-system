package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.ApiResponse;
import com.aziz.ums_backend.dto.ForgetPasswordRequest;
import com.aziz.ums_backend.dto.ResetPasswordRequest;
import com.aziz.ums_backend.service.PasswordRecoveryService;
import com.aziz.ums_backend.util.exceptions.InvalidTokenException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/password-recovery")
@RequiredArgsConstructor
public class PasswordRecoveryController {
    private final PasswordRecoveryService passwordRecoveryService;

    @PutMapping("/forget-password")
    public ResponseEntity<ApiResponse<String>> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request) {
        passwordRecoveryService.forgetPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("Verification token sent to your email"));
    }

    @PutMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        boolean success = passwordRecoveryService.verifyAndResetPassword(request.getEmail(), request.getToken(), request.getNewPassword());
        if (!success) throw new InvalidTokenException("Invalid or expired token");
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
    }
}
