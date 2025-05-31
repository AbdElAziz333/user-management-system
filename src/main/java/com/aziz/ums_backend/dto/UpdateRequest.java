package com.aziz.ums_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateRequest {
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String password;
    String gender;
    LocalDate dateOfBirth;
}