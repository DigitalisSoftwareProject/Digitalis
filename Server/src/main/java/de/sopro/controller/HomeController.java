package de.sopro.controller;

import de.sopro.model.User;
import de.sopro.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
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

<<<<<<< HEAD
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
=======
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
	
>>>>>>> ab3ab67b77af92e882d1b0fca3a7ce0c53854d6b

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

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user) {
        // Passwort verschlüsseln
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        userRepository.save(user);
        return "redirect:/login";
    }
}
