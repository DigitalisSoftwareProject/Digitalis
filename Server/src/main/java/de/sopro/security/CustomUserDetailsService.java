package de.sopro.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import de.sopro.repository.*;
import de.sopro.model.*;
import java.util.Optional; 

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private ReporterRepository reporterRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        Optional<? extends GeneralUser> optionalUser =
                userRepository.findByUsername(username)
                        .map(u -> (GeneralUser) u)
                        .or(() -> adminRepository.findByUsername(username).map(a -> (GeneralUser) a))
                        .or(() -> reporterRepository.findByUsername(username).map(r -> (GeneralUser) r));

        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        GeneralUser user = optionalUser.get();
        
        // Rolle basierend auf dem Benutzertyp setzen
         String role = "USER"; // Default user
        if (user instanceof Admin) {
            role = "ADMIN";
        } else if (user instanceof Reporter) {
            role = "REPORTER";
        }
    
        System.out.println("User: " + user.getUsername() + " mit Rolle: " + role);
    
     return org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(role)
            .build();


    }
}
