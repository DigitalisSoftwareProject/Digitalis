package de.sopro.controller;

import de.sopro.model.User;
import de.sopro.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class HomeController {

	@Autowired
    PasswordEncoder passwordEncoder;

	@Autowired
	AdminRepository adminRepository;
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	ReporterRepository reporterRepository;
	 
	@Autowired
	ObjectRepository objectRepository;
	
	@Autowired
	FormRepository formRepository;
	
	@Autowired
	NotificationboxRepository notificationRepository;
	

    @GetMapping("/")
    public String showHome(Model model) {
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String homepage() {
        return "homepage";
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        return "login";
    }

    @GetMapping("/registrieren")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
    
    // Prüfen ob Username bereits in einem der drei Repositories existiert
        boolean usernameExists = adminRepository.existsByUsername(user.getUsername()) ||
                           userRepository.existsByUsername(user.getUsername()) ||
                           reporterRepository.existsByUsername(user.getUsername());
    
         if (usernameExists) {
            model.addAttribute("error", "Benutzername bereits vergeben. Bitte wählen Sie einen anderen.");
            return "register"; // Zurück zum Registrierungsformular
        }
    
        // Passwort verschlüsseln
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
    
        userRepository.save(user);
        return "redirect:/login";
    }
}
