package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.UserMapper;
import com.aziz.ums_backend.util.exceptions.EmailInUseException;
import com.aziz.ums_backend.util.exceptions.InvalidPasswordException;
import com.aziz.ums_backend.util.messages.ApiMessages;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;
    private final CommonService commonService;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public CurrentUserDto getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUserEntity(userDetails);

        return CurrentUserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .gender(user.getGender())
                .role(user.getRole())
                .dateOfBirth(user.getDateOfBirth())
                .registeredAt(user.getRegisteredAt())
                .build();
    }

    @Transactional
    public void updateCurrentUserProfile(ProfileUpdateRequest request, UserDetails userDetails) {
        Assert.notNull(request, "Profile update request must not be null");

        User user = getCurrentUserEntity(userDetails);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());

        repository.save(user);
    }

    @Transactional
    public void updateCurrentUserPassword(PasswordUpdateRequest request, UserDetails userDetails) {
        Assert.notNull(request, "Password update request must not be null");

        User user = getCurrentUserEntity(userDetails);

        if (!encoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        if (encoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new InvalidPasswordException("New password cannot be the same as the current password");
        }

        user.setPassword(encoder.encode(request.getNewPassword()));
        repository.save(user);
    }

    @Transactional
    public void deleteCurrentUserProfile(UserDetails userDetails, HttpServletResponse response) {
        User user = getCurrentUserEntity(userDetails);
        jwtService.clearJwtCookie(response);
        repository.delete(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        List<User> users = repository.findAll();
        List<UserDto> userDtos = new LinkedList<>();

        for (User user : users) {
            UserDto userDto = mapper.userToUserDTO(user);
            userDtos.add(userDto);
        }

        return userDtos;
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        return mapper.userToUserDTO(commonService.fetchUserById(id));
    }

    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        return mapper.userToUserDTO(commonService.fetchUserByEmail(email));
    }

    @Transactional
    public UserDto registerUser(RegisterRequest registerRequest) {
        if (repository.existsByEmail(registerRequest.getEmail())) {
            throw new EmailInUseException(ApiMessages.EMAIL_IN_USE.getMessage());
        } else {
            User user = mapper.requestToUser(registerRequest);
            user.setPassword(encoder.encode(registerRequest.getPassword()));
            repository.save(user);
            return mapper.userToUserDTO(user);
        }
    }

    @Transactional
    public void deleteUserById(Long id) {
        User user = commonService.fetchUserById(id);
        repository.delete(user);
    }

    @Transactional
    public void deleteUserByEmail(String email) {
        User user = commonService.fetchUserByEmail(email);
        repository.delete(user);
    }

    private User getCurrentUserEntity(UserDetails userDetails) {
        Assert.notNull(userDetails, "User Details must not be null");

        return commonService.fetchUserByEmail(userDetails.getUsername());
    }
}