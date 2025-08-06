package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Optional;

import static com.aziz.ums_backend.TestDataUtility.createUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomOAuth2UserServiceTest {
    @InjectMocks
    private CustomOAuth2UserService service;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DefaultOAuth2UserService delegate;

    @Mock
    private OAuth2UserRequest request;

    @Mock
    private OAuth2User oAuth2User;

    private User user;

    @BeforeEach
    void setUp() {
        user = createUser();
    }

    @Test
    void loadUser_loadExistingUser_shouldNotCreateNewUser() {
        when(delegate.loadUser(request)).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        OAuth2User result = service.loadUser(request);

        assertEquals(oAuth2User, result);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loadUser_shouldCreateNewUser() {
        when(delegate.loadUser(request)).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(user.getEmail());
        when(oAuth2User.getAttribute("given_name")).thenReturn(user.getFirstName());
        when(oAuth2User.getAttribute("sub")).thenReturn("GOOGLE");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        OAuth2User result = service.loadUser(request);

        assertEquals(oAuth2User, result);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals(user.getEmail(), savedUser.getEmail());
        assertEquals(user.getFirstName(), savedUser.getFirstName());
        assertEquals("", savedUser.getLastName());
        assertEquals("", savedUser.getPassword());
        assertEquals(AuthProvider.GOOGLE, savedUser.getAuthProvider());
        assertEquals("GOOGLE", savedUser.getProviderId());
        assertEquals(Role.ROLE_USER, savedUser.getRole());
    }

    @Test
    void loadUser_shouldThrowOAuth2AuthenticationException() {
        when(delegate.loadUser(request)).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(null);

        assertThrows(OAuth2AuthenticationException.class, () -> service.loadUser(request));

        verify(userRepository, never()).save(any());

    }
}