package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.config.JwtConfig;
import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.jwt.JwtUtils;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.service.AuthService;
import com.aziz.ums_backend.service.EmailService;
import com.aziz.ums_backend.service.UserVerificationService;
import com.aziz.ums_backend.service.OtpService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final PendingUserRepository pendingUserRepository;
    private final UserVerificationService userVerificationService;
    private final EmailService emailService;
    private final AuthService authService;
    private final JwtUtils jwtUtils;
    private final JwtConfig jwtConfig;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateToken(authentication);
        ResponseCookie cookie = ResponseCookie.from(jwtConfig.getCookieName(), jwt)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofSeconds(jwtConfig.getMaxAge()))
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(new AuthResponse("Login successful", jwt));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<String>> signup(@Valid @RequestBody RegisterRequest registerRequest) {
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
        otpService.sendOtpToEmail(registerRequest.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Verification code sent to your email"));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<String>> verifyUser(@RequestBody @Valid OtpRequest otpRequest) {
        boolean result = userVerificationService.verifyAndCreateUser(otpRequest.getEmail(), otpRequest.getOtp());

        if (!result) {
         return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired OTP"));
        }

        emailService.sendEmailVerified(otpRequest.getEmail(), userRepository.findByEmail(otpRequest.getEmail()).orElseThrow().getFirstName());
        return ResponseEntity.ok(ApiResponse.success("Account verified and created successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logoutUser(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }
}