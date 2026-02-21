package com.example.jwtauthproject;

//import com.example.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration       // ← This is a configuration class for Spring
@EnableWebSecurity   // ← Enable Spring Security
public class SecurityConfig {

    /**
     * Password encryption - IMPORTANT for security
     * Never store plain text passwords!
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // Encrypts passwords
        // BCrypt = algorithm that makes password into hash
        // Example: "password123" → "$2a$10$9BXX3CppX5..."
        // Cannot reverse it (one-way)
    }

    /**
     * BEAN 2: Authentication Manager
     * Handles login validation
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * BEAN 3: Security Filter Chain
     * Main configuration for security rules
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for stateless API (we're using JWT, not sessions)
                // DISABLE CSRF (we use JWT instead of sessions)
                .csrf(csrf -> csrf.disable())

                // Set session management to stateless
                // USE STATELESS SESSION (each request is independent)
                // Without this: Spring stores session in server memory
                // With stateless: Request has JWT, we don't need to store anything
                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                ))

                // CONFIGURE WHICH ENDPOINTS NEED AUTHENTICATION
                .authorizeHttpRequests(auth -> auth
                        // These endpoints don't need authentication
                        .requestMatchers("/api/auth/login", // User login
                                         "/api/auth/signup" // User registration
                        ).permitAll()  // Public ← Anyone can access
                        .requestMatchers("/api/public/**").permitAll() // Public
                        // Everything else needs authentication
                        .anyRequest().authenticated()                                         // All others need JWT
                );

        // Add JWT filter before Spring's UsernamePasswordAuthenticationFilter
        http.addFilterBefore(
                jwtAuthenticationFilter(),
                UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }

    /**
     * Register our JWT filter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }
}
