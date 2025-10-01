package de.sopro.controller;

import de.sopro.model.*;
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

    // Method to ask for all forms
    public List<HomepageObjects> allForms(String newlink) {
        List<Form> formList = (List<Form>) formRepository.findAll();
        List<HomepageObjects> websiteObjects = new ArrayList<>();
        for (Form form : formList) {
            String link = newlink + form.getName();
            websiteObjects.add(new HomepageObjects(link, form.getName()));
        }
        return websiteObjects;
    }
    // Method to create a 2D-List of objects for a table
    public List<List<String>> tableOfObjects(Status status, String name) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            Optional<List<DataObject>> maybeObjects = objectRepository.findByForm(form);
            if (maybeObjects.isPresent()) {
                List<DataObject> dataObjectList = maybeObjects.get();
                // Frontend needs a 2D-List: first rows (all objects), then columns (object attributes)
                List<List<String>> objects = new ArrayList<>();
                for (DataObject dataObject : dataObjectList) {
                    if (dataObject.getStatus() == status) {
                        List<String> objectattributes = new ArrayList<>();
                        objectattributes.add(dataObject.getObjectID().toString());
                        objectattributes.add(dataObject.getCreationDate().toString());
                        objectattributes.add(dataObject.getUser().getUserId().toString());
                        List<ObjectAttribute> objectAttributeList = dataObject.getObjectAttributes();
                        for (ObjectAttribute objectAttribute : objectAttributeList) {
                            objectattributes.add(objectAttribute.getAttributevalue());
                        }
                        objects.add(objectattributes);
                    }
                }
                return objects;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    // Returns the homepage for the reporter
    @GetMapping("/reporter/home")
    public String reporterHomepage(Model model) {
        // Two Objects to display the three buttons on the reporter homepage
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/reporter/meldeformulare",
                "alle Meldeformulare"));
        //homepageObjectsList.add(new HomepageObjects("/reporter/statistik",
        //        "Statistik einsehen"));
        model.addAttribute("items", homepageObjectsList);
        model.addAttribute("role", "reporter");
        return "homepage";
    }

    // Returns the list of all forms
    @GetMapping("/reporter/meldeformulare")
    public String allForms(Model model) {
        List<HomepageObjects> websiteObjects = allForms("/reporter/meldeformulare/objekt-liste/");
        model.addAttribute("items", websiteObjects);
        return "list";
    }

    // Returns all objects of one specific form
    @GetMapping("/reporter/meldeformulare/objekt-liste/{name}")
    public String allObjects(@PathVariable String name, Model model) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            // Frontend needs an attriute description for the table
            List<String> strings = new ArrayList<>();
            strings.add("Objekt-ID");
            strings.add("Erstelldatum");
            strings.add("User-ID");
            List<Attribute> attributes = form.getAttributes();
            for (Attribute attribute : attributes) {
                strings.add(attribute.getName());
            }
            model.addAttribute("attributes", strings);
            // Frontend needs a 2D-List: first rows (all objects), then columns (object attributes)
            List<List<String>> objects = tableOfObjects(Status.RELEASED, name);
            if (objects != null) {
                model.addAttribute("items", objects);
                model.addAttribute("action", "nothing");
                return "overview";
            } else {
                model.addAttribute("error", "Ein Fehler bei der Suche nach dem Formular oder Objekten ist aufgetreten");
                return "error";
            }
        } else {
            model.addAttribute("error", "Formular konnte nicht gefunden werden");
            return "error";
        }
    }

    /* Nicht mehr geschafft
    // Returns the statistic page of all objects
    @GetMapping("/reporter/statistik")
    public String statistics(Model model) {
        model.addAttribute("objects", objectRepository.findAll());
        return "statistik";
    }
     */
}
