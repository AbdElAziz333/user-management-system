package com.aziz.ums_backend.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserRequest (
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8) String password,
        @Pattern(regexp = "^\\+?[0-9\\-\\s]+$") String phoneNumber,
        String gender,
        @Past LocalDate dateOfBirth
) {}
