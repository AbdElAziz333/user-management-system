package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.LoginRequest;
import com.aziz.ums_backend.dto.OtpRequest;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.jwt.JwtUtils;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.repository.PendingUserRepository;
import com.aziz.ums_backend.repository.UserRepository;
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
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final OtpService otpService;
    private final PendingUserRepository pendingUserRepository;
    private final UserVerificationService userVerificationService;
    private final EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<String> authenticateUser(@RequestBody @Valid LoginRequest loginRequest, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateToken(authentication);
        ResponseCookie cookie = ResponseCookie.from("jwt", jwt)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofHours(10))
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok("Login successful.");
    }

    @PostMapping("/signup")
    public ResponseEntity<String> registerUser(@RequestBody @Valid RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT) // 409 status code
                    .body("Error: Email is already in use.");
        }

        PendingUser user = new PendingUser();
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setGender(registerRequest.getGender());
        user.setDateOfBirth(registerRequest.getDateOfBirth());
        pendingUserRepository.save(user);

        otpService.sendOtpToEmail(registerRequest.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body("Verification code sent to your email.");
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyUser(@RequestBody OtpRequest otpRequest) {
        boolean result = userVerificationService.verifyAndCreateUser(otpRequest.getEmail(), otpRequest.getOtp());

        if (!result) {
         return ResponseEntity.badRequest().body("Invalid or expired otp.");
        }

        emailService.sendEmailVerified(otpRequest.getEmail(), userRepository.findByEmail(otpRequest.getEmail()).get().getFirstName());
        return ResponseEntity.ok("Account verified and created successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logoutUser(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok("Logged out successfully");
    }
}