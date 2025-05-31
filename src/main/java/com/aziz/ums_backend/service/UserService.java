package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.RegisterResponse;
import com.aziz.ums_backend.dto.UpdateRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import com.aziz.ums_backend.util.ResponseKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final UserValidationService validationService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public RegisterResponse getUserById(Long id) {
        validationService.validateUserId(id);
        log.info("Fetching user with id: {}", id);

        return repository.findById(id).map(userMapper::convertToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<RegisterResponse> getAllUsers() {
        log.info("Fetching all users");
        return repository.findAll().stream().map(userMapper::convertToResponse).toList();
    }

    public ResponseKey registerUser(RegisterRequest registerRequest) {
        if (repository.existsByEmail(registerRequest.getEmail())) {
            log.warn("Attempt to register with an already in-use email: {}", registerRequest.getEmail());
            return ResponseKey.EMAIL_IN_USE;
        } else {
            User user = userMapper.convertToEntity(registerRequest);
            user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            repository.save(user);

            log.info("User registered successfully with email: {}", user.getEmail());
            return ResponseKey.USER_REGISTERED;
        }
    }

    public ResponseKey updateUser(Long id, UpdateRequest updateRequest) {
        validationService.validateUserId(id);

        User existingUser = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseKey.USER_NOT_FOUND.getMessage()));

        if (!existingUser.getEmail().equals(updateRequest.getEmail())
                && repository.existsByEmail(updateRequest.getEmail())) {
            log.warn("Email already in use. User ID: {}, Attempted Email: {}", id, updateRequest.getEmail());
            return ResponseKey.EMAIL_IN_USE;
        }

        applyUpdatedFields(existingUser, updateRequest);
        repository.save(existingUser);
        log.info("User Updated Successfully. User ID: {}", id);
        return ResponseKey.USER_UPDATED;
    }

    public ResponseKey deleteUser(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseKey.USER_DELETED;
        } else {
            return ResponseKey.USER_NOT_FOUND;
        }
    }

    public void applyUpdatedFields(User existingUser, UpdateRequest updateRequest) {
        Optional.ofNullable(updateRequest.getFirstName()).ifPresent(existingUser::setFirstName);
        Optional.ofNullable(updateRequest.getLastName()).ifPresent(existingUser::setLastName);
        Optional.ofNullable(updateRequest.getEmail()).ifPresent(existingUser::setEmail);
        Optional.ofNullable(updateRequest.getPassword()).ifPresent(existingUser::setPassword);
        Optional.ofNullable(updateRequest.getPhoneNumber()).ifPresent(existingUser::setPhoneNumber);
        Optional.ofNullable(updateRequest.getGender()).ifPresent(existingUser::setGender);
        Optional.ofNullable(updateRequest.getDateOfBirth()).ifPresent(existingUser::setDateOfBirth);

        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
        }
    }
}