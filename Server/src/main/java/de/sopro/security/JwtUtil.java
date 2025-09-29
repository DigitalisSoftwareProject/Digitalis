package de.sopro.security;

import de.sopro.model.User;
import org.springframework.security.core.userdetails.UserDetails;

import de.sopro.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.Collections;


import java.util.function.Function;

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
                .claim("userId", user.getUserId())    // store user ID
                //.claim("firstname", user.getFirstname()) // optional claims
                //.claim("lastname", user.getLastname())
                .claim("role", "ROLE_USER")           // only user role for app
                .setIssuedAt(new Date(System.currentTimeMillis()))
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

    /**
     * Extract username from JWT token.
     * @param token the JWT token
     * @return username or null if invalid
     */
    public static String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract user ID from JWT token.
     * @param token the JWT token
     * @return user ID or null if invalid
     */
    public static Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    /**
     * Extract role from JWT token.
     * @param token the JWT token
     * @return role or null if invalid
     */
    public static String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extract expiration date from JWT token.
     * @param token the JWT token
     * @return expiration date or null if invalid
     */
    public static Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract issued at date from JWT token.
     * @param token the JWT token
     * @return issued at date or null if invalid
     */
    public static Date extractIssuedAt(String token) {
        return extractClaim(token, Claims::getIssuedAt);
    }

    /**
     * Extract a specific claim from JWT token.
     * @param token the JWT token
     * @param claimsResolver function to resolve the claim
     * @return the claim value or null if invalid
     */
    public static <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        try {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Extract all claims from JWT token.
     * @param token the JWT token
     * @return Claims object
     * @throws JwtException if token is invalid
     */
    private static Claims extractAllClaims(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if JWT token is expired.
     * @param token the JWT token
     * @return true if expired, false otherwise
     */
    public static boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration != null && expiration.before(new Date());
    }

    /**
     * Validate JWT token against UserDetails.
     * @param token the JWT token
     * @param userDetails the UserDetails object
     * @return true if valid, false otherwise
     */
    public static boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username != null && 
                username.equals(userDetails.getUsername()) && 
                !isTokenExpired(token));
    }

    /**
     * Validate JWT token against username.
     * @param token the JWT token
     * @param username the username to validate against
     * @return true if valid, false otherwise
     */
    public static boolean validateToken(String token, String username) {
        final String tokenUsername = extractUsername(token);
        return (tokenUsername != null && 
                tokenUsername.equals(username) && 
                !isTokenExpired(token));
    }

    /**
     * Check if JWT token is valid (not expired and properly signed).
     * @param token the JWT token
     * @return true if valid, false otherwise
     */
    public static boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Get remaining time until token expires.
     * @param token the JWT token
     * @return remaining time in milliseconds, -1 if token is invalid or expired
     */
    public static long getTimeUntilExpiration(String token) {
        Date expiration = extractExpiration(token);
        if (expiration == null) {
            return -1;
        }
        long timeLeft = expiration.getTime() - System.currentTimeMillis();
        return Math.max(0, timeLeft);
    }

    /**
     * Create a token with custom expiration time.
     * @param user the User entity
     * @param expirationMs expiration time in milliseconds
     * @return signed JWT token
     */
    public static String generateTokenWithCustomExpiration(User user, long expirationMs) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getUserId())
                .claim("role", "ROLE_USER")
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Refresh an existing token (create new token with fresh expiration).
     * @param token the existing JWT token
     * @return new JWT token with fresh expiration, or null if original token is invalid
     */
    public static String refreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String username = claims.getSubject();
            Long userId = claims.get("userId", Long.class);
            String role = claims.get("role", String.class);

            if (username != null && userId != null) {
                return Jwts.builder()
                        .setSubject(username)
                        .claim("userId", userId)
                        .claim("role", role != null ? role : "ROLE_USER")
                        .setIssuedAt(new Date(System.currentTimeMillis()))
                        .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                        .signWith(key)
                        .compact();
            }
        } catch (JwtException | IllegalArgumentException e) {
            // Invalid token
            return null;
        }
        return null;
    }

    /**
     * Get token expiration time in milliseconds.
     * @return token expiration time
     */
    public static long getExpirationMs() {
        return EXPIRATION_MS;
    }
}
