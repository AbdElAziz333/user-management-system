package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.UserRequest;
import com.aziz.ums_backend.dto.UserResponse;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.ResourceNotFoundException;
import com.aziz.ums_backend.util.ResponseKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
    public UserResponse getUserById(Long id) {
        validationService.validateUserId(id);
        log.info("Fetching user with id: {}", id);

        return repository.findById(id).map(userMapper::convertToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");
        return repository.findAll().stream().map(userMapper::convertToResponse).toList();
    }

    public ResponseKey registerUser(UserRequest userRequest) {
        validationService.validateUser(userRequest);

        if (repository.existsByEmail(userRequest.email())) {
            log.warn("Attempt to register with an already in-use email: {}", userRequest.email());
            return ResponseKey.EMAIL_IN_USE;
        } else {
            User user = userMapper.convertToEntity(userRequest);
            user.setPassword(passwordEncoder.encode(userRequest.password()));
            repository.save(user);

            log.info("User registered successfully with email: {}", user.getEmail());
            return ResponseKey.USER_REGISTERED;
        }
    }

    public ResponseKey updateUser(Long id, UserRequest userRequest) {
        validationService.validateUserId(id);
        validationService.validateUser(userRequest);

        User existingUser = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseKey.USER_NOT_FOUND.getMessage()));

        if (!existingUser.getEmail().equals(userRequest.email())
                && repository.existsByEmail(userRequest.email())) {
            log.warn("Email already in use. User ID: {}, Attempted Email: {}", id, userRequest.email());
            return ResponseKey.EMAIL_IN_USE;
        }

        applyUpdatedFields(existingUser, userRequest);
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

    private void applyUpdatedFields(User existingUser, UserRequest userRequest) {
        Optional.ofNullable(userRequest.firstName()).ifPresent(existingUser::setFirstName);
        Optional.ofNullable(userRequest.lastName()).ifPresent(existingUser::setLastName);
        Optional.ofNullable(userRequest.email()).ifPresent(existingUser::setEmail);
        Optional.ofNullable(userRequest.password()).ifPresent(existingUser::setPassword);
        Optional.ofNullable(userRequest.phoneNumber()).ifPresent(existingUser::setPhoneNumber);
        Optional.ofNullable(userRequest.gender()).ifPresent(existingUser::setGender);
        Optional.ofNullable(userRequest.dateOfBirth()).ifPresent(existingUser::setDateOfBirth);

        if (userRequest.password() != null && !userRequest.password().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.password()));
        }
    }
}