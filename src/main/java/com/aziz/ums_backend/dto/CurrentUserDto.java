package com.aziz.ums_backend.dto;

import com.aziz.ums_backend.util.Gender;
import com.aziz.ums_backend.util.Role;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CurrentUserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Gender gender;
    private Role role;
    private LocalDate dateOfBirth;
    private LocalDate registeredAt;
}