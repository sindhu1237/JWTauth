package com.example.jwtauthproject;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * This filter runs on EVERY request to verify JWT token
 * Extends OncePerRequestFilter = runs once per request (not multiple times)
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;
    /**
     * Main method that runs on every request
     * Parameters:
     * - request: The incoming HTTP request
     * - response: The HTTP response we'll send
     * - filterChain: Chain of other filters
     */
    @Override
    protected void doFilterInternal(
            /*  Is it main method that runs on every request? Yes, it is.
            How? Because we extend OncePerRequestFilter, Spring automatically calls this method
             for every incoming HTTP request. We don't call it ourselves; Spring does.
             This is how filters work in Spring Security. They intercept requests before they
             reach our controllers, allowing us to perform actions like authentication and
             authorization.
            */
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            // Step 1: Extract JWT token from Authorization header
            String jwt = extractJwtFromRequest(request);
            // Looks for: "Authorization: Bearer <token>"
            // Extracts: <token>

            // Step 2: If token exists and is valid
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {

                // Step 3: Get username from token
                String username = tokenProvider.getUsernameFromToken(jwt);

                // Step 4: Create authentication object
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username, null, new ArrayList<>()  // authorities/roles
                        );
                // STEP 5: Add request details to authentication
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // STEP 6: Set authentication in Spring Security context
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("JWT validation successful for user: {}", username);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context", ex);
        }

        // STEP 7: Continue with next filter in chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header
     * Expected format: "Authorization: Bearer <token>"
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        // ↑ Gets value of Authorization header
        // Example: "Authorization: Bearer eyJhbGci..."
        // bearerToken = "Bearer eyJhbGci..."


        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);  // Remove "Bearer " prefix
            // Remove "Bearer " (7 characters)
            // "Bearer eyJhbGci..." → "eyJhbGci..."

        }
        return null;  // No Authorization header or wrong format
    }
}