package de.sopro.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

// Für HTTP Request/Response:
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Für IOException:
import java.io.IOException;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF komplett für API deaktivieren
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**", "/h2-console/**")
            )
                
            // Session-Management: API sollte stateless sein, Web braucht Sessions
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
                
            // Authorize requests
            .authorizeHttpRequests((requests) -> requests
                // Öffentlicher Zugang für API Login und Register
                .requestMatchers("/api/login", "/api/registrieren").permitAll()
                
                // Alle anderen API Endpunkte brauchen JWT Authentication
                .requestMatchers("/api/**").authenticated()
                
                // Web-Interface: Allow public access to login, register, CSS and H2 console
                .requestMatchers("/", "/login", "/register", "/css/**", "/h2-console/**").permitAll()
                
                // Web-Interface: authenticated access
                .requestMatchers("/home").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reporter/**").hasRole("REPORTER")
                .requestMatchers("/user/**").hasRole("USER")
                
                // Any other request requires authentication
                .anyRequest().authenticated()
            )
            
            // Form-Login nur für Web-Interface anwenden, nicht für API
            .formLogin((form) -> form
                .loginPage("/login")
                .successHandler(authenticationSuccessHandler())
                .permitAll()
            )
            
            // Configure logout
            .logout((logout) -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            
            // JWT Filter vor UsernamePasswordAuthenticationFilter hinzufügen
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            
            // Headers für H2 Console
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new SimpleUrlAuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, 
                                              HttpServletResponse response, 
                                              Authentication authentication) throws IOException {
                
                String redirectUrl = "/user/home"; // Default
                
                // Prüfe die Rollen
                for (GrantedAuthority authority : authentication.getAuthorities()) {
                    String role = authority.getAuthority();
                    if (role.equals("ROLE_ADMIN")) {
                        redirectUrl = "/admin/home";
                        break;
                    } else if (role.equals("ROLE_REPORTER")) {
                        redirectUrl = "/reporter/home";
                        break;
                    } else if (role.equals("ROLE_USER")) {
                        redirectUrl = "/user/home";
                        break;
                    }
                }
                
                System.out.println("Umleitung nach Login: " + redirectUrl);
                getRedirectStrategy().sendRedirect(request, response, redirectUrl);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }
}