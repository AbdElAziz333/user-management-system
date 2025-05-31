package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.RegisterResponse;
import com.aziz.ums_backend.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserMapper {
    RegisterResponse convertToResponse(User user) {
        return new RegisterResponse(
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

    User convertToEntity(RegisterRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());
        return user;
    }
}
