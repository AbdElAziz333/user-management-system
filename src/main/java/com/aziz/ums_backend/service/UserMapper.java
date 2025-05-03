package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.UserRequest;
import com.aziz.ums_backend.dto.UserResponse;
import com.aziz.ums_backend.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserMapper {
    UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getGender(),
                user.getDateOfBirth(),
                user.getRegisteredAt()
        );
    }

    User convertToEntity(UserRequest request) {
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setGender(request.gender());
        user.setDateOfBirth(request.dateOfBirth());
        return user;
    }
}
