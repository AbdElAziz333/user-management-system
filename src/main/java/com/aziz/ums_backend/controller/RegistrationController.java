package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.ApiResponse;
import com.aziz.ums_backend.dto.OtpRequest;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.service.EmailService;
import com.aziz.ums_backend.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegistrationController {
    private final RegistrationService registrationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PendingUserRepository pendingUserRepository;
    private final EmailService emailService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<String>> signupUser(@Valid @RequestBody RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("Error: Email is already in use."));
        }

        PendingUser user = PendingUser.builder()
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .gender(registerRequest.getGender())
                .dateOfBirth(registerRequest.getDateOfBirth())
                .build();

        pendingUserRepository.save(user);
        registrationService.sendOtpToEmail(registerRequest.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Verification code sent to your email"));
    }

    @PostMapping("/otp")
    public ResponseEntity<ApiResponse<String>> verifyUser(@RequestBody @Valid OtpRequest otpRequest) {
        boolean result = registrationService.verifyAndCreateUser(otpRequest.getEmail(), otpRequest.getOtp());

        if (!result) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired OTP"));
        }

        emailService.sendEmailVerified(otpRequest.getEmail(), userRepository.findByEmail(otpRequest.getEmail()).orElseThrow().getFirstName());
        return ResponseEntity.ok(ApiResponse.success("Account verified and created successfully"));
    }
}