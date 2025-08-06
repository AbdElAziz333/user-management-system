package com.aziz.ums_backend.util;

import com.aziz.ums_backend.dto.CurrentUserDto;
import com.aziz.ums_backend.dto.ProfileUpdateRequest;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.UserDto;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class UserMapper {
    public User requestToUser(RegisterRequest request) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(request.getPassword())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .role(Role.ROLE_USER)
                .providerId(null)
                .authProvider(AuthProvider.LOCAL)
                .registeredAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }

    public User pendingUserToUser(PendingUser pendingUser) {
        return User.builder()
                .firstName(pendingUser.getFirstName())
                .lastName(pendingUser.getLastName())
                .email(pendingUser.getEmail())
                .password(pendingUser.getPassword())
                .gender(pendingUser.getGender())
                .dateOfBirth(pendingUser.getDateOfBirth())
                .role(Role.ROLE_USER)
                .authProvider(AuthProvider.LOCAL)
                .providerId(null)
                .registeredAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }

    public UserDto userToUserDTO(User user) {
        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .gender(user.getGender())
                .dateOfBirth(user.getDateOfBirth())
                .build();
    }

    public PendingUser registerRequestToPendingUser(RegisterRequest request) {
        return PendingUser.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(request.getPassword())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .build();
    }

    public CurrentUserDto userToCurrentUserDTO(User user) {
        return CurrentUserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .gender(user.getGender())
                .role(user.getRole())
                .dateOfBirth(user.getDateOfBirth())
                .registeredAt(user.getRegisteredAt())
                .build();
    }

    public ProfileUpdateRequest userToProfileUpdateRequest(User user) {
        return ProfileUpdateRequest.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .gender(user.getGender())
                .dateOfBirth(user.getDateOfBirth())
                .build();
    }
}