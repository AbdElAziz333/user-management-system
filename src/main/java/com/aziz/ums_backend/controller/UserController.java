package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserDto>> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(service.getCurrentUser(userDetails)));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<ApiResponse<String>> updateMyProfile(@Valid @RequestBody ProfileUpdateRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        service.updateCurrentUserProfile(request, userDetails);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully"));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<String>> updateMyPassword(@Valid @RequestBody PasswordUpdateRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        service.updateCurrentUserPassword(request, userDetails);
        return ResponseEntity.ok(ApiResponse.success("Password updated successfully"));
    }

    @DeleteMapping("/me/delete")
    public ResponseEntity<ApiResponse<String>> deleteCurrentUserAccount(@AuthenticationPrincipal UserDetails userDetails, HttpServletResponse response) {
        service.deleteCurrentUserProfile(userDetails, response);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllUsers()));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(service.getUserById(id)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<UserDto>> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(ApiResponse.success(service.getUserByEmail(email)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> addUser(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(service.registerUser(registerRequest)));
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUserById(@PathVariable Long id) {
        service.deleteUserById(id);
        return ResponseEntity.ok(ApiResponse.success(String.format("User with id %s deleted successfully", id)));
    }

    @DeleteMapping("/email/{email}")
    public ResponseEntity<ApiResponse<String>> deleteUserByEmail(@PathVariable String email) {
        service.deleteUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(String.format("User with email %s deleted successfully", email)));
    }
}