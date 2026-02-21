package com.example.jwtauthproject;

//package com.example.controller;
//
//import com.example.LoginRequest;
//import com.example.dto.LoginResponse;
//import com.example.dto.SignupRequest;
//import com.example.model.User;
//import com.example.repository.UserRepository;
//import com.example.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
// Logger
@RestController  // ← This is a REST API controller (returns JSON)
@RequestMapping("/api/auth")  // ← All endpoints start with /api/auth
public class AuthController {

    @Autowired
    private UserRepository userRepository; // For database operations

    @Autowired
    private JwtTokenProvider jwtTokenProvider; // For creating JWT tokens

    @Autowired
    private PasswordEncoder passwordEncoder; // For hashing passwords


    /**
     * ENDPOINT 1: User Signup
     * POST /api/auth/signup
     * Body: { "username": "john", "password": "123456", "email": "john@example.com" }
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        // @RequestBody = Spring converts JSON to SignupRequest object
        // Example JSON:
        // {
        //   "username": "john",
        //   "password": "password123",
        //   "email": "john@example.com"
        // }
        // ↓ Automatically converted to SignupRequest object

        // STEP 1: Check if username already exists
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            // existsByUsername() returns true/false
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Username already exists"));
        }

        // STEP 2: Check if email already exists
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Email already exists"));
        }

        // STEP 3: Create new User object
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        // STEP 4: Encrypt password before saving
        // ❌ WRONG: user.setPassword(signupRequest.getPassword());
        // ✅ CORRECT: Hash the password
        // Encrypt password before saving - VERY IMPORTANT!
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        // Example:
        // Input: "password123"
        // Output: "$2a$10$9BXX3CppX5..."

        // STEP 5: Set default role and status

        user.setRole("ROLE_USER");  // Default role for new users
        user.setActive(true);

        // STEP 6: Save user to database
        userRepository.save(user);
        // This creates a row in users table

        // STEP 7: Log the event (for debugging/monitoring)
        log.info("User registered successfully: {}", user.getUsername());

        // STEP 8: Return success response
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201 Created
                .body(Map.of("message", "User registered successfully"));
    }

    /**
     * ENDPOINT 2: User Login
     * POST /api/auth/login
     * Body: { "username": "john", "password": "123456" }
     * Returns: JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // Input JSON:
        // {
        //   "username": "john",
        //   "password": "password123"
        // }

        // STEP 1: Find user by username in database
        User user = userRepository
                .findByUsername(loginRequest.getUsername())
                .orElse(null);
         // .findByUsername() returns Optional<User>
        // .orElse(null) means: return null if not found

        // STEP 2: Check if user exists
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED) // 401 Unauthorized
                    .body(Map.of("message", "Invalid username or password"));
        }

        // Step 3: Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        // Step 4: Password is correct - Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getUsername());

        log.info("User logged in successfully: {}", user.getUsername());

        // Step 5: Return token and user info
        LoginResponse response = new LoginResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                "Login successful"
        );

        return ResponseEntity.ok(response);
        // Automatically converted to JSON:
        // {
        //   "token": "eyJhbGc...",
        //   "username": "john",
        //   "email": "john@example.com",
        //   "role": "ROLE_USER",
        //   "message": "Login successful"
        // }
    }
}