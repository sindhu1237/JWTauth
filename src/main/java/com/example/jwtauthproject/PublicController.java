package com.example.jwtauthproject;

//package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    /**
     * PUBLIC ENDPOINT: No JWT required
     * GET /api/public/hello
     */
    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Hello! No authentication required.");
    }

    /**
     * PUBLIC ENDPOINT: Info about the API
     * GET /api/public/info
     */
    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "name", "JWT Authentication API",
                "version", "1.0.0",
                "description", "Example Spring Boot JWT implementation"
        );
    }
}