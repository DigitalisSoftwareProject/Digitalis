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
import org.springframework.http.HttpMethod;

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
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**","/admin/meldeformulare/new", "/api/user/meldeformulare/**", "/admin/objekt/status-ändern/**", "/admin/objekt/loeschen/**", "/api/user/objekt/revision/**", "/admin/meldeformulare/import"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests((requests) -> requests
                // API-Endpunkte: Nur POST-Anfragen für Login/Register, Rest ist geschützt
                .requestMatchers(HttpMethod.POST, "/api/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/registrieren").permitAll() // Benennung des API-Endpunkts korrigieren
                .requestMatchers(HttpMethod.POST, "/api/user/meldeformulare/**").permitAll()
                    .requestMatchers(HttpMethod.PUT, "/api/user/objekt/revision/**").permitAll()
                .requestMatchers("/api/**").authenticated()

                // Web-Interface:
                .requestMatchers("/", "/login", "/register", "/css/**", "/h2-console/**", "/images/**", "/admin/objekt/status-ändern/**", "/admin/objekt/loeschen/**", "/admin/meldeformulare/import").permitAll()
                .requestMatchers("/home").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reporter/**").hasRole("REPORTER")
                .requestMatchers("/user/**").hasRole("USER")

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
            .loginPage("/login")
            .successHandler(authenticationSuccessHandler())
            .failureHandler((request, response, exception) -> {
                String requestPath = request.getRequestURI();
                if (requestPath.startsWith("/api/")) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("""
                        {
                        "error": "Login failed",
                        "status": "error",
                        "message": "Invalid username or password"
                        }
                    """);
                } else {
                    response.sendRedirect("/login?error");
                }
            })
            .permitAll()
            )

            .logout((logout) -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    String requestPath = request.getRequestURI();
                    if (requestPath.startsWith("/api/")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write(
                            "{\"error\":\"Unauthorized\",\"status\":\"error\",\"message\":\"Authentication required\"}"
                        );
                    } else {
                        response.sendRedirect("/login");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    String requestPath = request.getRequestURI();
                    if (requestPath.startsWith("/api/")) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write(
                            "{\"error\":\"Access Denied\",\"status\":\"error\",\"message\":\"Insufficient permissions\"}"
                        );
                    } else {
                        response.sendRedirect("/login?denied");
                    }
                })
            );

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
