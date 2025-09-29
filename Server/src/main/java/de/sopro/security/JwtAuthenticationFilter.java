package de.sopro.security;

import de.sopro.security.JwtUtil;
// Spring Security imports
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// Servlet imports for handling HTTP requests/responses
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Java imports
import java.io.IOException;

/**
 * JwtAuthenticationFilter checks incoming HTTP requests for a JWT in the Authorization header.
 * If a valid JWT is found, it sets the Authentication in the SecurityContext.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Get the Authorization header from the request
        String authHeader = request.getHeader("Authorization");

        // Check if the header contains a Bearer token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Remove "Bearer " prefix

            // Validate the JWT and get an Authentication object (custom JwtUtil)
            Authentication auth = JwtUtil.getAuthentication(token);

            // Set the authentication in the SecurityContext
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        // Continue the filter chain
        filterChain.doFilter(request, response);
    }
}
