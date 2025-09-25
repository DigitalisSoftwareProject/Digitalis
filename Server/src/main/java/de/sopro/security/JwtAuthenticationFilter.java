package de.sopro.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Für API-Requests, die nicht öffentlich sind, JWT prüfen
        String requestPath = request.getRequestURI();
        if (requestPath.startsWith("/api/") &&
            !requestPath.equals("/api/login") &&
            !requestPath.equals("/api/registrieren")) {

            String authorizationHeader = request.getHeader("Authorization");
            String token = null;
            String username = null;

            // Header existiert und hat das richtige Format
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
                try {
                    username = JwtUtil.extractUsername(token);
                } catch (Exception e) {
                    // Token ist ungültig (z.B. falsche Signatur)
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"error\":\"Invalid JWT token\",\"status\":\"error\"}");
                    response.setContentType("application/json");
                    return;
                }
            } else {
                // Header fehlt oder hat falsches Format
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Missing or invalid Authorization header\",\"status\":\"error\"}");
                response.setContentType("application/json");
                return;
            }

            // Authentifizierung, wenn Username gefunden wurde
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

                if (JwtUtil.validateToken(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                } else {
                    // Token ist abgelaufen oder ungültig
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"error\":\"Expired or invalid JWT token\",\"status\":\"error\"}");
                    response.setContentType("application/json");
                    return;
                }
            }
        }
        
        // Führe die Filterkette fort
        filterChain.doFilter(request, response);
    }
}
