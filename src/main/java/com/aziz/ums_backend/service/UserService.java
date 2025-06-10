package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.exceptions.InvalidInputException;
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
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        validateId(id);
        log.info("Fetching user with id: {}", id);

        Optional<User> optionalUser = repository.findById(id);

        return optionalUser.orElse(null);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return repository.findAll();
    }

    public ResponseKey registerUser(RegisterRequest registerRequest) {
        if (repository.existsByEmail(registerRequest.getEmail())) {
            log.warn("Attempt to register with an already in-use email: {}", registerRequest.getEmail());
            return ResponseKey.EMAIL_IN_USE;
        } else {
            User user = userMapper.requestToUser(registerRequest);
            user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            repository.save(user);

            log.info("User registered successfully with email: {}", user.getEmail());
            return ResponseKey.USER_REGISTERED;
        }
    }

//    public ResponseKey updateUser(Long id, UpdateRequest updateRequest) {
//        validateId(id);
//
//        User existingUser = repository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException(ResponseKey.USER_NOT_FOUND.getMessage()));
//
//        if (!existingUser.getEmail().equals(updateRequest.getEmail())
//                && repository.existsByEmail(updateRequest.getEmail())) {
//            log.warn("Email already in use. User ID: {}, Attempted Email: {}", id, updateRequest.getEmail());
//            return ResponseKey.EMAIL_IN_USE;
//        }
//
//        applyUpdatedFields(existingUser, updateRequest);
//        repository.save(existingUser);
//        log.info("User Updated Successfully. User ID: {}", id);
//        return ResponseKey.USER_UPDATED;
//    }

    public ResponseKey deleteUser(Long id) {
        validateId(id);

        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseKey.USER_DELETED;
        } else {
            return ResponseKey.USER_NOT_FOUND;
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidInputException("User ID must be a positive number");
        }
    }

//    public void applyUpdatedFields(User existingUser, UpdateRequest updateRequest) {
//        Optional.ofNullable(updateRequest.getFirstName()).ifPresent(existingUser::setFirstName);
//        Optional.ofNullable(updateRequest.getLastName()).ifPresent(existingUser::setLastName);
//        Optional.ofNullable(updateRequest.getEmail()).ifPresent(existingUser::setEmail);
//        Optional.ofNullable(updateRequest.getPassword()).ifPresent(existingUser::setPassword);
//        Optional.ofNullable(updateRequest.getPhoneNumber()).ifPresent(existingUser::setPhoneNumber);
//        Optional.ofNullable(updateRequest.getGender()).ifPresent(existingUser::setGender);
//        Optional.ofNullable(updateRequest.getDateOfBirth()).ifPresent(existingUser::setDateOfBirth);
//
//        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isEmpty()) {
//            existingUser.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
//        }
//    }
}