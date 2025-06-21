package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.PasswordUpdateRequest;
import com.aziz.ums_backend.dto.ProfileUpdateRequest;
import com.aziz.ums_backend.dto.UserDto;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.UserMapper;
import com.aziz.ums_backend.util.exceptions.InvalidPasswordException;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return userMapper.userToUserDTO(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id)));
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        List<User> users = repository.findAll();
        List<UserDto> userDtos = new LinkedList<>();

        for (User user : users) {
            UserDto userDto = userMapper.userToUserDTO(user);
            userDtos.add(userDto);
        }

        return userDtos;
    }

//    public String registerUser(RegisterRequest registerRequest) {
//        if (repository.existsByEmail(registerRequest.getEmail())) {
//            log.warn("Attempt to register with an already in-use email: {}", registerRequest.getEmail());
//            return "Email is already in use";
//        } else {
//            User user = userMapper.requestToUser(registerRequest);
//            user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
//            user.setRole(Role.ROLE_USER);
//            repository.save(user);
//
//            log.info("User registered successfully with email: {}", user.getEmail());
//            return "User registered successfully";
//        }
//    }

    public void updateUserProfile(ProfileUpdateRequest request, UserDetails userDetails) {
        String email = userDetails.getUsername();

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());

        repository.save(user);
    }

    public void updateUserPassword(PasswordUpdateRequest request, UserDetails userDetails) {
        String email = userDetails.getUsername();

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        repository.save(user);
    }

    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        repository.deleteById(id);
    }
}