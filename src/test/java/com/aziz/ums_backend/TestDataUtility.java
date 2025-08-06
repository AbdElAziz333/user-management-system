package com.aziz.ums_backend;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Gender;
import com.aziz.ums_backend.util.enums.Role;

import java.time.LocalDate;

public class TestDataUtility {
    private static final Long ID = 1L;
    private static final String FIRSTNAME = "Mohamed";
    private static final String LASTNAME = "Ahmed";
    private static final String EMAIL = "mohamedahmed123@example.com";
    private static final String PASSWORD = "mohamedahmed123";
    private static final Gender GENDER = Gender.MALE;
    private static final LocalDate DOB = LocalDate.of(2005, 12, 11);

    public static User createUser() {
        return User.builder()
                .id(ID)
                .firstName(FIRSTNAME)
                .lastName(LASTNAME)
                .email(EMAIL)
                .password(PASSWORD)
                .gender(GENDER)
                .role(Role.ROLE_USER)
                .authProvider(AuthProvider.LOCAL)
                .providerId(null)
                .dateOfBirth(DOB)
                .registeredAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }

    public static UserDto createUserDto() {
        return UserDto.builder()
                .id(1L)
                .firstName(FIRSTNAME)
                .lastName(LASTNAME)
                .email(EMAIL)
                .gender(GENDER)
                .dateOfBirth(DOB)
                .build();
    }

    public static RegisterRequest createRegisterRequest() {
        return RegisterRequest.builder()
                .firstName(FIRSTNAME)
                .lastName(LASTNAME)
                .email(EMAIL)
                .password(PASSWORD)
                .gender(GENDER)
                .dateOfBirth(DOB)
                .build();
    }

    public static PendingUser createPendingUser() {
        return PendingUser.builder()
                .id("ObjectId")
                .firstName(FIRSTNAME)
                .lastName(LASTNAME)
                .email(EMAIL)
                .password(PASSWORD)
                .gender(GENDER)
                .dateOfBirth(DOB)
                .registeredAt(LocalDate.now())
                .build();
    }

    public static PasswordUpdateRequest createPasswordUpdateRequest() {
        return PasswordUpdateRequest.builder()
                .currentPassword(PASSWORD)
                .newPassword("ahmedmohamed1234")
                .build();
    }

    public static ProfileUpdateRequest createProfileUpdateRequest() {
        return ProfileUpdateRequest.builder()
                .firstName(FIRSTNAME)
                .lastName(LASTNAME)
                .gender(GENDER)
                .dateOfBirth(DOB)
                .build();
    }

    public static OtpRequest createOtpRequest() {
        return OtpRequest.builder()
                .email(EMAIL)
                .otp("123456")
                .build();
    }

    public static LoginRequest createLoginRequest() {
        return LoginRequest.builder()
                .email(EMAIL)
                .password(PASSWORD)
                .build();
    }

    public static ResetPasswordRequest createResetPasswordRequest() {
        return ResetPasswordRequest.builder()
                .email(EMAIL)
                .token("random-token")
                .newPassword("new-password")
                .build();
    }
}