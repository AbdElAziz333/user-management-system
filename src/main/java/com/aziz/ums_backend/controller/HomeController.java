package com.aziz.ums_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/")
@RestController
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
