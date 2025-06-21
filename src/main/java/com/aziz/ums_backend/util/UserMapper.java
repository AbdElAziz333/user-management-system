package com.aziz.ums_backend.util;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.UserDto;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User requestToUser(RegisterRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());
        return user;
    }

    public User pendingUserToUser(PendingUser pendingUser) {
        User user = new User();
        user.setFirstName(pendingUser.getFirstName());
        user.setLastName(pendingUser.getLastName());
        user.setEmail(pendingUser.getEmail());
        user.setPassword(pendingUser.getPassword()); // already encoded
        user.setGender(pendingUser.getGender());
        user.setDateOfBirth(pendingUser.getDateOfBirth());
        user.setRegisteredAt(pendingUser.getCreatedAt());
        user.setUpdatedAt(pendingUser.getUpdatedAt());

        return user;
    }

    public UserDto userToUserDTO(User user) {
        UserDto userDto = new UserDto();
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
        userDto.setGender(user.getGender());
        userDto.setDateOfBirth(user.getDateOfBirth());
        return userDto;
    }
}