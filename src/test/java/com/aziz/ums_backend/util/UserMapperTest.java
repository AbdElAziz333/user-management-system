package com.aziz.ums_backend.util;

import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.UserDto;
import com.aziz.ums_backend.model.PendingUser;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.aziz.ums_backend.TestDataUtility.*;
import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {
    private UserMapper mapper;

    @BeforeEach
    void setup() {
        this.mapper = new UserMapper();
    }

    @Test
    void requestToUserTest() {
        RegisterRequest request = createRegisterRequest();
        User user = mapper.requestToUser(request);

        assertEquals(request.getFirstName(), user.getFirstName());
        assertEquals(request.getLastName(), user.getLastName());
        assertEquals(request.getEmail(), user.getEmail());
        assertEquals(request.getPassword(), user.getPassword());
        assertEquals(request.getGender(), user.getGender());
        assertEquals(Role.ROLE_USER, user.getRole());
        assertEquals(AuthProvider.LOCAL, user.getAuthProvider());
        assertEquals(request.getDateOfBirth(), user.getDateOfBirth());
        assertEquals(LocalDate.now(), user.getRegisteredAt());
        assertEquals(LocalDate.now(), user.getUpdatedAt());
        assertNull(user.getProviderId());
    }

    @Test
    void pendingUserToUserTest() {
        PendingUser pendingUser = createPendingUser();
        User user = mapper.pendingUserToUser(pendingUser);

        assertEquals(pendingUser.getFirstName(), user.getFirstName());
        assertEquals(pendingUser.getLastName(), user.getLastName());
        assertEquals(pendingUser.getEmail(), user.getEmail());
        assertEquals(pendingUser.getPassword(), user.getPassword());
        assertEquals(pendingUser.getGender(), user.getGender());
        assertEquals(pendingUser.getDateOfBirth(), user.getDateOfBirth());
        assertEquals(Role.ROLE_USER, user.getRole());
        assertEquals(AuthProvider.LOCAL, user.getAuthProvider());
        assertNull(user.getProviderId());
        assertEquals(pendingUser.getRegisteredAt(), user.getRegisteredAt());
        assertEquals(LocalDate.now(), user.getUpdatedAt());
    }

    @Test
    void userToUserDtoTest() {
        User user = createUser();
        UserDto dto = mapper.userToUserDTO(user);

        assertEquals(user.getId(), dto.getId());
        assertEquals(user.getFirstName(), dto.getFirstName());
        assertEquals(user.getLastName(), dto.getLastName());
        assertEquals(user.getEmail(), dto.getEmail());
        assertEquals(user.getGender(), dto.getGender());
        assertEquals(user.getDateOfBirth(), dto.getDateOfBirth());
    }

    @Test
    void registerRequestToPendingUserTest() {
        RegisterRequest registerRequest = createRegisterRequest();
        PendingUser pendingUser = mapper.registerRequestToPendingUser(registerRequest);

        assertEquals(registerRequest.getFirstName(), pendingUser.getFirstName());
        assertEquals(registerRequest.getLastName(), pendingUser.getLastName());
        assertEquals(registerRequest.getEmail(), pendingUser.getEmail());
        assertEquals(registerRequest.getPassword(), pendingUser.getPassword());
        assertEquals(registerRequest.getGender(), pendingUser.getGender());
        assertEquals(registerRequest.getDateOfBirth(), pendingUser.getDateOfBirth());


    }
}