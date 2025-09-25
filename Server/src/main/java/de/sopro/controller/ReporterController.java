package de.sopro.controller;

import de.sopro.model.DataObject;
import de.sopro.model.Form;
import de.sopro.model.HomepageObjects;
import de.sopro.repository.FormRepository;
import de.sopro.repository.ObjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class ReporterController {

    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    // Returns the homepage for the reporter
    @GetMapping("/reporter/home")
    public String reporterHomepage(Model model) {
        // Two Objects to display the three buttons on the reporter homepage
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/reporter/meldeformulare",
                "alle Meldeformulare"));
        homepageObjectsList.add(new HomepageObjects("/reporter/statistik",
                "Statistik einsehen"));
        model.addAttribute("items", homepageObjectsList);
        return "homepage";
    }

    // Returns the list of all forms
    @GetMapping("/reporter/meldeformulare")
    public String allForms(Model model) {
        model.addAttribute("forms", formRepository.findAll());
        return "list";
    }

    // Returns all objects of one specific form
    @GetMapping("/reporter/meldeformulare/objekt-liste/{name}")
    public String allObjects(@PathVariable String name, Model model) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()){
            Form form = maybeForm.get();
            Optional<List<DataObject>> maybeObject = objectRepository.findByForm(form);
            if (maybeObject.isPresent()){
                List<DataObject> dataObjectList = maybeObject.get();
                model.addAttribute("objects", dataObjectList);
                return "overview";
            } else {
                model.addAttribute("objects", "Es gibt keine Objekte zum Formular");
                return "overview";
            }
        } else {
            model.addAttribute("error", "Formular konnte nicht gefunden werden");
            return "error";
        }
    }

    // Returns the statistic page of all objects
    @GetMapping("/reporter/statistik")
    public String statistics(Model model) {
        model.addAttribute("objects", objectRepository.findAll());
        return "statistik";
    }
}
