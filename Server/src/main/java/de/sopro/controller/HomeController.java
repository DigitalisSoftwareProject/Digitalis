package de.sopro.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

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

	// Show custom register page
	@GetMapping("/registrieren")
	public String registerMask(Model model) {
		return "register";
	}
}
