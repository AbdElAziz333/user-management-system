package com.aziz.ums_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class RegisterResponse {
    Long id;
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String gender;
    LocalDate dateOfBirth;
    LocalDate registeredAt;
}