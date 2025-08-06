package com.aziz.ums_backend.service;

import com.aziz.ums_backend.dto.*;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.UserMapper;
import com.aziz.ums_backend.util.exceptions.EmailInUseException;
import com.aziz.ums_backend.util.exceptions.InvalidPasswordException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static com.aziz.ums_backend.TestDataUtility.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @InjectMocks
    private UserService service;

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private UserMapper mapper;

    @Mock
    private CommonService commonService;

    @Mock
    private JwtService jwtService;


    @Mock
    private UserDetails userDetails;

    @Mock
    private HttpServletResponse response;

    private User user;
    private PasswordUpdateRequest passwordUpdateRequest;
    private ProfileUpdateRequest profileUpdateRequest;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setup() {
        user = createUser();
        passwordUpdateRequest = createPasswordUpdateRequest();
        profileUpdateRequest = createProfileUpdateRequest();
        registerRequest = createRegisterRequest();
    }

    @Test
    void getCurrentUser_shouldSuccess() {
        when(userDetails.getUsername()).thenReturn(user.getEmail());
        when(commonService.fetchUserByEmail(any())).thenReturn(user);

        CurrentUserDto dto = service.getCurrentUser(userDetails);

        assertEquals(user.getId(), dto.getId());
        assertEquals(user.getFirstName(), dto.getFirstName());
        assertEquals(user.getLastName(), dto.getLastName());
        assertEquals(user.getEmail(), dto.getEmail());
        assertEquals(user.getGender(), dto.getGender());
        assertEquals(user.getDateOfBirth(), dto.getDateOfBirth());
        assertEquals(user.getRole(), dto.getRole());
        assertEquals(user.getRegisteredAt(), dto.getRegisteredAt());
    }

    @Test
    void updateCurrentUserProfile_shouldSuccess() {
        when(userDetails.getUsername()).thenReturn(user.getEmail());
        when(commonService.fetchUserByEmail(any())).thenReturn(user);

        service.updateCurrentUserProfile(profileUpdateRequest, userDetails);

        verify(repository, times(1)).save(user);
    }

    @Test
    void updateCurrentUserProfile_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> service.updateCurrentUserProfile(null, userDetails));

        verify(repository, times(0)).save(any());
    }

    @Test
    void updateCurrentUserPassword_shouldSuccess() {
        String encodedNewPassword = "encodedNewPassword";

        when(userDetails.getUsername()).thenReturn(user.getEmail());
        when(commonService.fetchUserByEmail(any())).thenReturn(user);
        when(encoder.matches(passwordUpdateRequest.getCurrentPassword(), user.getPassword())).thenReturn(true);
        when(encoder.matches(passwordUpdateRequest.getNewPassword(), user.getPassword())).thenReturn(false);
        when(encoder.encode(passwordUpdateRequest.getNewPassword())).thenReturn(encodedNewPassword);

        service.updateCurrentUserPassword(passwordUpdateRequest, userDetails);

        assertEquals(encodedNewPassword, user.getPassword());
        verify(repository).save(user);
    }

    @Test
    void updateCurrentUserPassword_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> service.updateCurrentUserPassword(null, userDetails));

        verify(repository, times(0)).save(any());
    }

    @Test
    void updateCurrentUserPassword_shouldThrowInvalidPasswordException() {
        when(commonService.fetchUserByEmail(any())).thenReturn(user);
        when(encoder.matches(passwordUpdateRequest.getCurrentPassword(), user.getPassword())).thenReturn(false);

        assertThrows(InvalidPasswordException.class, () -> service.updateCurrentUserPassword(passwordUpdateRequest, userDetails));

        verify(repository, times(0)).save(user);
    }

    @Test
    void updateCurrentUserPassword_shouldThrowInvalidPasswordExceptionWhenNewPasswordIsSameAsOldPassword() {
        when(userDetails.getUsername()).thenReturn(user.getEmail());
        when(commonService.fetchUserByEmail(any())).thenReturn(user);
        when(encoder.matches(passwordUpdateRequest.getCurrentPassword(), user.getPassword())).thenReturn(true);
        when(encoder.matches(passwordUpdateRequest.getNewPassword(), user.getPassword())).thenReturn(true);

        assertThrows(InvalidPasswordException.class, () -> service.updateCurrentUserPassword(passwordUpdateRequest, userDetails));

        verify(repository, times(0)).save(user);
    }

    @Test
    void deleteCurrentUserProfile_shouldSuccess() {
        when(userDetails.getUsername()).thenReturn(user.getEmail());
        when(commonService.fetchUserByEmail(any())).thenReturn(user);

        service.deleteCurrentUserProfile(userDetails, response);

        verify(jwtService, times(1)).clearJwtCookie(response);
        verify(repository, times(1)).delete(user);
    }

    @Test
    void getAllUsersTest() {
        List<User> usersList = List.of(user);
        UserDto dto = new UserDto();

        when(repository.findAll()).thenReturn(usersList);
        when(mapper.userToUserDTO(any())).thenReturn(dto);

        List<UserDto> result = service.getAllUsers();

        assertEquals(1, result.size());
        verify(mapper).userToUserDTO(user);
    }

    @Test
    void getUserByIdTest_shouldSuccess() {
        UserDto dto = createUserDto();

        when(commonService.fetchUserById(user.getId())).thenReturn(user);
        when(mapper.userToUserDTO(user)).thenReturn(dto);

        UserDto result = service.getUserById(user.getId());

        assertEquals(user.getFirstName(), result.getFirstName());
        assertEquals(user.getLastName(), result.getLastName());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getGender(), result.getGender());
        assertEquals(user.getDateOfBirth(), result.getDateOfBirth());
    }

    @Test
    void getUserByEmail_shouldSuccess() {
        UserDto dto = createUserDto();

        when(commonService.fetchUserByEmail(user.getEmail())).thenReturn(user);
        when(mapper.userToUserDTO(user)).thenReturn(dto);

        UserDto result = service.getUserByEmail(user.getEmail());
        assertEquals(user.getFirstName(), result.getFirstName());
        assertEquals(user.getLastName(), result.getLastName());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getGender(), result.getGender());
        assertEquals(user.getDateOfBirth(), result.getDateOfBirth());
    }

    @Test
    void registerUser_shouldSuccess() {
        when(repository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(mapper.requestToUser(registerRequest)).thenReturn(user);
        when(encoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(mapper.userToUserDTO(user)).thenReturn(new UserDto());

        UserDto result = service.registerUser(registerRequest);

        verify(repository).save(user);
        assertNotNull(result);
        assertEquals("encodedPassword", user.getPassword());

    }

    @Test
    void registerUser_shouldThrowEmailInUseException() {
        when(repository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(EmailInUseException.class, () -> service.registerUser(registerRequest));

        verify(repository, times(0)).save(user);
    }

    @Test
    void deleteUserById_shouldSuccess() {
        when(commonService.fetchUserById(user.getId())).thenReturn(user);

        service.deleteUserById(user.getId());

        verify(repository, times(1)).delete(user);
    }

    @Test
    void deleteUserByEmail_shouldSuccess() {
        when(commonService.fetchUserByEmail(user.getEmail())).thenReturn(user);

        service.deleteUserByEmail(user.getEmail());

        verify(repository, times(1)).delete(user);
    }
}