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

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Authorize requests
            .authorizeHttpRequests((requests) -> requests
                // Allow public access to login, register, CSS and H2 console
                .requestMatchers("/", "/login", "/register", "/css/**", "/h2-console/**").permitAll()
                // Only authenticated users can access /homepage
                .requestMatchers("/homepage").authenticated()
                // Any other request requires authentication
                .anyRequest().authenticated()
            )
            // Configure login form
            .formLogin((form) -> form
                .loginPage("/login")                // custom login page
                .defaultSuccessUrl("/homepage", true) // redirect to homepage after login
                .permitAll()
            )
            // Configure logout
            .logout((logout) -> logout
                .logoutSuccessUrl("/login?logout") // redirect to login page after logout
                .permitAll()
            )
            // Disable CSRF for H2 console and allow frames (needed for H2 console)
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions().sameOrigin());

        return http.build();
    }
/* 
	Delete this code in the future

    @Bean
    public UserDetailsService userDetailsService() {
        // In-memory user for testing
        UserDetails user = User.withDefaultPasswordEncoder()
                .username("user")
                .password("password")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(user);
    }

*/


	@Bean
	public PasswordEncoder passwordEncoder() {
    	return new BCryptPasswordEncoder();
}
}
