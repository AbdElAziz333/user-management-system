package com.aziz.ums_backend.security;

import com.aziz.ums_backend.config.JwtConfig;
import com.aziz.ums_backend.config.WebConfig;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final WebConfig webConfig;
    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                "",
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authToken);

        String jwt = jwtService.generateToken(authToken);

        ResponseCookie cookie = ResponseCookie.from(jwtConfig.getCookieName(), jwt)
                .httpOnly(true)
                .secure(false) // TODO: need to be more dynamic
                .path("/")
                .maxAge(Duration.ofSeconds(jwtConfig.getMaxAge()))
                .sameSite("Lax")
                .build();

        response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());
//        response.sendRedirect(webConfig.allowedOrigin + "/oauth2/success");
        response.sendRedirect("http://localhost:3001/oauth2/success");
    }
}