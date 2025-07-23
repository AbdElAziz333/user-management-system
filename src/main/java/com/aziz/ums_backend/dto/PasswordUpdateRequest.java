package com.aziz.ums_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordUpdateRequest {
    @NotBlank
    @Size(min = 8, max = 120)
    private String currentPassword;

    @NotBlank
    @Size(min = 8, max = 120)
    private String newPassword;
}