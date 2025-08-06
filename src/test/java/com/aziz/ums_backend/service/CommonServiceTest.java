package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.aziz.ums_backend.TestDataUtility.createUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommonServiceTest {
    @InjectMocks
    private CommonService service;

    @Mock
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setup() {
        this.user = createUser();
    }

    @Test
    void fetchUserByIdTest_shouldReturnUser() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        service.fetchUserById(user.getId());
        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    void fetchUserByIdTest_shouldThrowResourceNotFoundException() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.fetchUserById(user.getId()));

        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    void fetchUserByEmailTest_shouldReturnUser() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        service.fetchUserByEmail(user.getEmail());

        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }

    @Test
    void fetchUserByEmailTest_shouldThrowResourceNotFoundException() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.fetchUserByEmail(user.getEmail()));

        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }
}