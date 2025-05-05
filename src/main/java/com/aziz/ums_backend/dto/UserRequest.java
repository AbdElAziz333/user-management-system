package com.aziz.ums_backend.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Email @Size(max = 50) String email,
        @NotBlank @Size(min = 8, max = 120) String password,
        @Size(max = 20)
        @Pattern(regexp = "^\\+?[0-9\\-\\s]*$", message = "Invalid phone number") String phoneNumber,
        @NotBlank @Size(max = 20) String gender,
        @NotNull @Past LocalDate dateOfBirth
) {}