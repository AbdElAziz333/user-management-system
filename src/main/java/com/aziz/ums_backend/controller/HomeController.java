package com.aziz.ums_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RequestMapping("/")
@RestController
@RequiredArgsConstructor
public class HomeController {
    private final RestTemplate restTemplate;

    @GetMapping
    public String a() {
        restTemplate.getForObject("http://localhost:8080/home", String.class);
        return "Base URL!";
    }

    @GetMapping("/home")
    public String greetings() {
        return "Hello World!";
    }
}
