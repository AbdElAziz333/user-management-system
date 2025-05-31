package com.aziz.ums_backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/")
public class HomeController {
    @GetMapping
    public String a() {
        return "Base URL!";
    }

    @GetMapping("/home")
    public String greetings() {
        return "Hello World!";
    }
}
