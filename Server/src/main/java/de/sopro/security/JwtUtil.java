package de.sopro.security;


import de.sopro.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.Collections;


import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


/**
 * Utility class for creating and validating JWT tokens for app users.
 */
public class JwtUtil {

    // Secret key for signing JWTs (use a secure random key in production)
    private static final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Token validity: 30 minutes
    private static final long EXPIRATION_MS = 30 * 60 * 1000;

    /**
     * Generate a JWT token for a given user.
     * @param user the User entity
     * @return signed JWT token
     */
    public static String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())       // store username
                //.claim("firstname", user.getFirstname()) // optional claims
                //.claim("lastname", user.getLastname())
                .claim("role", "ROLE_USER")           // only user role for app
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key)
                .compact();
    }

    /**
     * Validate the token and create an Authentication object.
     * @param token the JWT token
     * @return Spring Security Authentication or null if invalid
     */
    public static Authentication getAuthentication(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject();

            if (username != null) {
                // Assign ROLE_USER for all app users
                return new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                );
            }
        } catch (JwtException | IllegalArgumentException e) {
            // Invalid token
            return null;
        }

        return null;
    }
}
