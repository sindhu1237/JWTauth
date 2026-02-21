package com.example.jwtauthproject;

//package com.example.controller;
//
//import com.example.model.User;
//import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    /**
     * PROTECTED ENDPOINT: Get current user profile
     * GET /api/users/me
     * Requires: Valid JWT token in Authorization header
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserProfile() {
        // Get username from security context (set by JWT filter)
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        // Find user in database
        User user = userRepository
                .findByUsername(username)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // Return user info (excluding password)
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("active", user.getActive());

        return ResponseEntity.ok(response);
    }

    /**
     * PROTECTED ENDPOINT: Get all users (admin only)
     * GET /api/users/all
     * Requires: Valid JWT token in Authorization header
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}