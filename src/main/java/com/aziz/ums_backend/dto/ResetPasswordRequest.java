package com.aziz.ums_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ResetPasswordRequest {
    @Email
    private String email;

    @NotBlank
    private String token;

    @NotBlank
    @Size(min = 8)
    private String newPassword;
}