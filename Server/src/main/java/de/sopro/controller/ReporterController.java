package de.sopro.controller;

import de.sopro.repository.FormRepository;
import de.sopro.repository.ObjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import de.sopro.model.Reporter;

@Controller
public class ReporterController {

    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    // Returns the homepage for the reporter
    @GetMapping("/reporter/homepage")
    public String reporterHomepage(Model mode) {
        return "homepage";
    }

    /* 
    // Returns the list of all forms
    @GetMapping("/reporter/meldeformulare")
    public String allForms(Model model) {
        model.addAttribute("forms", formRepository.findAll());
        return "list";
    }
    // Returns all objects of one specific form
    @GetMapping("/reporter/meldeformulare/objekt-liste/{name}")
    public String allObjects(@RequestParam String name, Model model) {
        //model.addAttribute("objects", objectRepository.findByForm(name));
        return "overview";
    }

    // Returns the statistic page of all objects
    @GetMapping("/reporter/statistik")
    public String statistics(Model model) {
        model.addAttribute("objects", objectRepository.findAll());
        return "statistik";
    }
    */
}
