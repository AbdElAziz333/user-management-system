package com.aziz.ums_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    private final StringRedisTemplate redisTemplate;

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_DURATION_SECONDS = 300; // 5 minutes

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if ("/auth/login".equals(request.getRequestURI()) && "POST".equals(request.getMethod())) {
            String email = request.getParameter("email");
            String ip = extractClientIp(request);

            if (email != null) {
                String key = "rate_limit:" + email + ":" + ip;
                Long attempts = redisTemplate.opsForValue().increment(key);

                if (attempts != null && attempts == 1) {
                    //first attempt --> set TTL
                    redisTemplate.expire(key, Duration.ofSeconds(BLOCK_DURATION_SECONDS));
                }

                if (attempts != null && attempts > MAX_ATTEMPTS) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Too many failed login attempts. Try again later.\"}");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0];
        }

        return request.getRemoteAddr();
    }
}