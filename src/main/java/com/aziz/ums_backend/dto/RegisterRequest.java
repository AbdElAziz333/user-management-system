package com.aziz.ums_backend.dto;

import com.aziz.ums_backend.util.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "Firstname is required")
    private String firstName;

    @NotBlank(message = "Lastname is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "It should be an valid email")
    private String email;

//    @NotBlank(message = "Password is required")
//    @Size(min = 8, message = "Password must be longer than 8 characters")
    private String password;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotNull(message = "Date of birth is required")
    @Past
    private LocalDate dateOfBirth;
}