package com.aziz.ums_backend.dto;

import java.time.LocalDate;

public record UserResponse
        (Long id, String firstName, String lastName,
        String email, String phoneNumber, String gender,
        LocalDate dateOfBirth, LocalDate registeredAt) {}
