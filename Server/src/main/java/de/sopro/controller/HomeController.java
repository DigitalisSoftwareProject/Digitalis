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

import java.util.List;

@Controller
public class HomeController {
	// Dependency Injection for all Repositories that are needed
	/*
	 * @Autowired
	 * AdminRepository adminRepository;
	 * 
	 * @Autowired
	 * UserRepository userRepository;
	 * 
	 * @Autowired
	 * ReporterRepository reporterRepository;
	 * 
	 * @Autowired
	 * ObjectRepository objectRepository;
	 * 
	 * @Autowired
	 * FormRepository formRepository;
	 * 
	 * @Autowired
	 * NotificationboxRepository notificationRepository;
	 */
	/*
	 * BRAUCHEN WIR NICHT
	 * // Value is overridden via injection from file application.properties
	 * 
	 * @Value("${home.welcome}")
	 * private String message = "dummy";
	 */

	// Returns the default welcome html page
	@GetMapping("/")
	public String showHome(Model model) {
		model.addAttribute("message", "Hello World");
		return "hello";
	}

	// Show the login page
	@GetMapping("/login")
	public String loginMask(Model model) {
		return "login";
	}

	/*
	 * Braucht man anscheinend wegen Security Klassen nicht
	 * // Send Login-Data to Backend
	 * 
	 * @PostMapping("/login")
	 * public String loginUser(@RequestParam String username,
	 * 
	 * @RequestParam String password,
	 * Model model) {
	 * if (userRepository.findByUsername(username).isEmpty()) {
	 * // there is no user with this username
	 * if (adminRepository.findByUsername(username).isEmpty()) {
	 * // there is no admin with this username
	 * if (reporterRepository.findByUsername(username).isEmpty()) {
	 * // there is no reporter with this username
	 * // no general user found
	 * model.addAttribute("error", "Benutzer konnte nicht gefunden werden");
	 * return "login";
	 * } else {
	 * // there is a reporter with this username
	 * List<Reporter> reporterList = reporterRepository.findByUsername(username);
	 * for (Reporter reporter : reporterList){
	 * if (reporter.getPassword().equals(password)){
	 * // successful reporter login
	 * model.addAttribute("values", reporterRepository.findAll());
	 * return "homepage";
	 * } else {
	 * // reporter password was wrong
	 * model.addAttribute("error", "Das Passwort ist falsch");
	 * return "login";
	 * }
	 * }
	 * }
	 * }
	 * else {
	 * // there is an admin with this username
	 * List<Admin> adminList = adminRepository.findByUsername(username);
	 * for (Admin admin : adminList){
	 * if (admin.getPassword().equals(password)){
	 * // successful admin login
	 * model.addAttribute("values", adminRepository.findAll());
	 * return "homepage";
	 * } else {
	 * // admin password was wrong
	 * model.addAttribute("error", "Das Passwort ist falsch");
	 * return "login";
	 * }
	 * }
	 * }
	 * } else {
	 * // there is a user with this username
	 * List<User> userList = userRepository.findByUsername(username);
	 * for (User user : userList){
	 * if (user.getPassword().equals(password)) {
	 * // successful user login
	 * model.addAttribute("values", userRepository.findAll());
	 * return "homepage";
	 * } else {
	 * // user password was wrong
	 * model.addAttribute("error", "Das Passwort ist falsch");
	 * return "login";
	 * }
	 * }
	 * }
	 * // unnecessary return, but there is an errormessage
	 * return "login";
	 * }
	 */

	// Show custom register page
	@GetMapping("/registrieren")
	public String registerMask(Model model) {
		return "register";
	}

	/*
	 * Braucht man anscheinend wegen Security Klassen nicht
	 * // Send Register-Data to Backend
	 * 
	 * @PostMapping("/registrieren")
	 * public String registerUser(Model model){
	 * }
	 */
}
