package com.aziz.ums_backend.service;

import com.aziz.ums_backend.util.exceptions.InvalidInputException;
import org.springframework.stereotype.Service;

@Service
public class UserValidationService {
    void validateUserId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidInputException("User ID must be a positive number");
        }
    }
}