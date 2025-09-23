package de.sopro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import de.sopro.repository.*;
import de.sopro.model.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private ReporterRepository reporterRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${home.welcome}")
    private String message = "dummy";

    @GetMapping("/")
    public String showHome(Model model) {
        model.addAttribute("message", message);
        return "redirect:/login";
    }

    @GetMapping("/homepage")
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

        System.out.println("Neuer User: " + user.getUsername() + ", Geb.: " + user.getBirthdate());
        System.out.println("Verschlüsseltes Passwort: " + encodedPassword);

        userRepository.save(user);
        return "redirect:/login";
    }
/* 
    @PostMapping("/login")
    public String loginUser(@RequestParam String username,
                            @RequestParam String password,
                            Model model) {

        System.out.println("Login-Versuch mit Username: " + username);

        // Suche in allen User-Repositories
        Optional<? extends GeneralUser> optionalUser =
                userRepository.findByUsername(username)
                        .map(u -> (GeneralUser) u)
                        .or(() -> adminRepository.findByUsername(username).map(a -> (GeneralUser) a))
                        .or(() -> reporterRepository.findByUsername(username).map(r -> (GeneralUser) r));

        if (optionalUser.isEmpty()) {
            System.out.println("Kein Benutzer gefunden: " + username);
            model.addAttribute("error", "Benutzer konnte nicht gefunden werden");
            return "login";
        }

        GeneralUser user = optionalUser.get();
        System.out.println("Benutzer gefunden: " + user.getUsername() + " vom Typ: " + user.getClass().getSimpleName());
        System.out.println("Passwort in DB: " + user.getPassword());

        // Prüfen, ob das Passwort stimmt
        if (!passwordEncoder.matches(password, user.getPassword())) {
            System.out.println("Falsches Passwort für Benutzer: " + username);
            model.addAttribute("error", "Das Passwort ist falsch");
            return "login";
        }

        System.out.println("Erfolgreiches Login für Benutzer: " + username);

        // Erfolgreich eingeloggt → Homepage
        model.addAttribute("user", user);
        return "homepage";
    }

	*/
}
