package com.aziz.ums_backend.service;

import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.util.AuthProvider;
import com.aziz.ums_backend.util.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User user = new DefaultOAuth2UserService().loadUser(request);
        String email = user.getAttribute("email");

        if (email == null) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setFirstName(user.getAttribute("given_name"));
            newUser.setLastName("");
            newUser.setEmail(email);
            newUser.setPassword("");
            newUser.setRole(Role.ROLE_USER);
            newUser.setAuthProvider(AuthProvider.GOOGLE);
            newUser.setProviderId(user.getAttribute("sub"));
            return userRepository.save(newUser);
        });

        return user;
    }
}