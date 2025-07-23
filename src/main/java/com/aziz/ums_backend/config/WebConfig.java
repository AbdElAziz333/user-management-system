package com.aziz.ums_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class WebConfig {
    @Value("${app.frontend-url}")
    public String allowedOrigin;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    public String getAllowedOrigin() {
        return this.allowedOrigin;
    }
}