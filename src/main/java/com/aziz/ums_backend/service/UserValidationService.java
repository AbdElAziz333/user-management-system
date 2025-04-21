package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.util.InvalidInputException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserValidationService {
    void validateUserId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidInputException("User ID must be a positive number");
        }
    }

    void validateUser(User user) {
        if (user == null) {
            throw new InvalidInputException("User cannot be null");
        }

        if (!StringUtils.hasText(user.getFirstName())) {
            throw new InvalidInputException("First name is required");
        }

        if (!StringUtils.hasText(user.getLastName())) {
            throw new InvalidInputException("Last name is required");
        }

        if (!StringUtils.hasText(user.getEmail()) || !isValidEmail(user.getEmail())) {
            throw new InvalidInputException("A valid email is required");
        }
    }

    boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    }
}