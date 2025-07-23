package com.aziz.ums_backend.util;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.UserDto;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Role;
import org.springframework.stereotype.Component;

@Component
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
                .providerId("")
                .authProvider(AuthProvider.LOCAL)
                .build();
    }

    public User pendingUserToUser(PendingUser pendingUser) {
        User user = new User();
        user.setFirstName(pendingUser.getFirstName());
        user.setLastName(pendingUser.getLastName());
        user.setEmail(pendingUser.getEmail());
        user.setPassword(pendingUser.getPassword()); // already encoded
        user.setGender(pendingUser.getGender());
        user.setDateOfBirth(pendingUser.getDateOfBirth());
        user.setRegisteredAt(pendingUser.getRegisteredAt());
        user.setUpdatedAt(pendingUser.getRegisteredAt());
        user.setRole(Role.ROLE_USER);
        user.setProviderId("");
        user.setAuthProvider(AuthProvider.LOCAL);

        return user;
    }

    public UserDto userToUserDTO(User user) {
        return UserDto.builder()
                // TODO: Id shouldn't set here?
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .gender(user.getGender())
                .dateOfBirth(user.getDateOfBirth())
                .build();
    }
}