package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ReporterController extends HomeController{

    @GetMapping("/reporter/homepage")
    public String reporterHomepage(Model mode){
        return "homepage";
    }

    @GetMapping("/reporter/meldeformulare")
    public String allForms(Model model){
        return "list";
    }

    @GetMapping("/reporter/meldeformulare/objekt-liste/{name}")
    public String allObjects(Model model){
        return "overview";
    }

    @GetMapping("/reporter/statistik")
    public String statistics(Model model){
        return "statistik";
    }
}
