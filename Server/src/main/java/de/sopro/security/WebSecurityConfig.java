package de.sopro.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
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

            // Standard Web-Anfragen
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // CSRF nur für Web, nicht für mobile  
            )
                
            // Authorize requests
            .authorizeHttpRequests((requests) -> requests
                // Allow public access to login, register, CSS and H2 console
                .requestMatchers("/", "/login", "/register", "/css/**", "/h2-console/**").permitAll()
                
                // Only authenticated users can access /homepage
                .requestMatchers("/home").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reporter/**").hasRole("REPORTER")
                .requestMatchers("/user/**").hasRole("USER")
                // Any other request requires authentication
                .anyRequest().authenticated()
            )
            // Configure login form
            .formLogin((form) -> form
                .loginPage("/login")                // custom login page
                .successHandler(authenticationSuccessHandler()) // <-- dein Custom Handler
                .permitAll()
            )
            // Configure logout
            .logout((logout) -> logout
                .logoutSuccessUrl("/login?logout") // redirect to login page after logout
                .permitAll()
            )
            // Disable CSRF for H2 console and allow frames (needed for H2 console)
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**", "/api/login"))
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
