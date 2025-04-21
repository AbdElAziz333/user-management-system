package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.ResponseKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.password.PasswordEncoder;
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

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        validationService.validateUserId(id);

        log.info("Fetching user with id: {}", id);
        Optional<User> user = repository.findById(id);

        return user.orElseGet(User::new);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return repository.findAll();
    }

    public ResponseKey registerUser(User user) {
        validationService.validateUser(user);

        if (repository.existsByEmail(user.getEmail())) {
            log.warn("Attempt to register with an already in-use email: {}", user.getEmail());
            return ResponseKey.EMAIL_IN_USE;
        } else {
            repository.save(user);
            log.info("User registered successfully with email: {}", user.getEmail());
            return ResponseKey.USER_REGISTERED;
        }
    }

    public ResponseKey updateUser(Long id, User updatedUser) {
        validationService.validateUserId(id);
        validationService.validateUser(updatedUser);

        User existingUser = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(ResponseKey.USER_NOT_FOUND.getMessage()));

        if (!(existingUser.getEmail().equals(updatedUser.getEmail()))
                && repository.existsByEmail(updatedUser.getEmail())) {
            log.warn("Email already in use. User ID: {}, Attempted Email: {}", id, updatedUser.getEmail());
            return ResponseKey.EMAIL_IN_USE;
        }

        applyUpdatedFields(existingUser, updatedUser);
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

    private void applyUpdatedFields(User existingUser, User updatedUser) {
        Optional.ofNullable(updatedUser.getFirstName()).ifPresent(existingUser::setFirstName);
        Optional.ofNullable(updatedUser.getLastName()).ifPresent(existingUser::setLastName);
        Optional.ofNullable(updatedUser.getEmail()).ifPresent(existingUser::setEmail);
        Optional.ofNullable(updatedUser.getPassword()).ifPresent(existingUser::setPassword);
        Optional.ofNullable(updatedUser.getPhoneNumber()).ifPresent(existingUser::setPhoneNumber);
        Optional.ofNullable(updatedUser.getGender()).ifPresent(existingUser::setGender);
        Optional.ofNullable(updatedUser.getDateOfBirth()).ifPresent(existingUser::setDateOfBirth);
    }
}