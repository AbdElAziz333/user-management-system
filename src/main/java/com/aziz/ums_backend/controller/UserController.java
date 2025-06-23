package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.service.JwtService;
import com.aziz.ums_backend.service.UserService;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    private final UserRepository repository;
    private final JwtService jwtService;

    @GetMapping("/my-profile")
    public ResponseEntity<ApiResponse<CurrentUserDto>> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        User user = repository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CurrentUserDto dto = CurrentUserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .gender(user.getGender())
                .role(user.getRole())
                .dateOfBirth(user.getDateOfBirth())
                .registeredAt(user.getRegisteredAt())
                .build();

        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = service.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id, HttpServletRequest request) {
        System.out.println("Session: " + request.getSession());
        UserDto user = service.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id, HttpServletResponse response) {
        jwtService.clearJwtCookie(response);
        service.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @PutMapping("/my-profile")
    public ResponseEntity<ApiResponse<String>> updateUserProfile(@Valid @RequestBody ProfileUpdateRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        service.updateUserProfile(request, userDetails);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully"));
    }

    @PutMapping("/my-password")
    public ResponseEntity<ApiResponse<String>> updateUserPassword(@Valid @RequestBody PasswordUpdateRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        service.updateUserPassword(request, userDetails);
        return ResponseEntity.ok(ApiResponse.success("Password updated successfully"));
    }
}