package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import de.sopro.service.XMLFormat;
import org.springframework.http.*;

@Controller
public class AdminController {

    @Autowired
    NotificationboxRepository notificationboxRepository;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    @Autowired
    UserRepository userRepository;

    // Returns the homepage for the admin
    @GetMapping("/admin/home")
    public String adminHomepage(Model model) {
        // Three Objects to display the three buttons on the admin homepage
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare/konfigurieren",
                "neues Meldeformular konfigurieren"));
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare",
                "Objekte einsehen"));
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare",
                "Meldeformular einsehen"));
        model.addAttribute("items", homepageObjectsList);
        return "homepage";
    }

    // returns the html page to configure a form
    @GetMapping("/admin/meldeformulare/konfigurieren")
    public String configureForm(Model model) {
        return "create-form";
    }

    // admin sends his new configured form to the backend to save it in the DB
    @PostMapping("/admin/meldeformulare/new")
    public String releaseForm(@RequestBody Form form, Model model) {
        try {
            Optional<Form> maybeForm = formRepository.findByName(form.getName());
            if (maybeForm.isEmpty()) {
                formRepository.save(form);
                return "redirect:/admin/home";
            } else {
                model.addAttribute("error", "Formular gibt es bereits");
                return "error";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Formular konnte nicht gespeichert werden");
            return "error";
        }
    }

    // Returns a list of all forms to choose one for object release
    @GetMapping("/admin/objektfreigabe")
    public String allForms(Model model) {
        // model.addAttribute("items",formRepository.findAll());
        // Example data for the web frontend to test html
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/testlink1", "Formular 1"));
        homepageObjectsList.add(new HomepageObjects("/testlink2", "Formular 2"));
        homepageObjectsList.add(new HomepageObjects("/testlink3", "Formular 3"));
        model.addAttribute("items", homepageObjectsList);
        return "list";
    }

    // Get page with all notifications for the admin
    @GetMapping("/admin/postfach")
    public String adminNotificationBox(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<Admin> maybeAdmin = adminRepository.findByUsername(username);
        if (maybeAdmin.isPresent()) {
            Admin admin = maybeAdmin.get();
            Optional<List<UserNotification>> maybeNotifications = notificationboxRepository.findByGeneralUser(admin);
            if (maybeNotifications.isPresent()) {
                List<UserNotification> notifications = maybeNotifications.get();
                model.addAttribute("notifications", notifications);
                return "overview";
            } else {
                model.addAttribute("notifications", "Es gibt keine Nachrichten");
                return "overview";
            }
        } else {
            model.addAttribute("error", "Es gab Probleme mit dem Admin Token");
            return "error";
        }
    }

    // Get page for importing a form
    @GetMapping("/admin/meldeformulare/import")
    public String formImportGet(Model model) {
        return "import-form";
    }
    /*
    // XML-Stuff
    public

    /*
     * Fehlende Implementierung der XMLFormat Klasse
     * // Importing the new form. After that the admin is sent back to the homepage
     * 
     * @PostMapping("/admin/meldeformulare/import")
     * public String formImportPost(@RequestBody XMLFormat xmlFile, Model model) {
     * xmlFile.saveInDB();
     * return "homepage";
     * }
     * 
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Export existing form into an xml-schema
     * 
     * @PutMapping("/admin/formular-export/{name}")
     * 
     * @ResponseBody
     * public String formExport(@RequestParam String name, Model model) {
     * List<Form> formList = formRepository.findByName(name);
     * for (Form form : formList) {
     * XMLFormat xmlFile = exportToXML(form);
     * }
     * return xmlFile;
     * }
     * 
     */
    // Changes the status of an object
    @PutMapping("/admin/objekt/status-ändern/{objektID}") public String changeObjectStatus(@PathVariable Long objektID,
            @RequestParam Status status, Model model) {
        try {
            Optional<DataObject> maybeObject = objectRepository.findById(objektID);
            if (maybeObject.isPresent()) {
                DataObject object = maybeObject.get();
                object.setStatus(status);
                objectRepository.save(object);
                return "redirect:/admin/home";
            } else {
                model.addAttribute("error", "Gemeldetes Objekt konnte nicht gefunden werden");
                return "error";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Statusänderung ist fehlgeschlagen");
            return "error";
        }
    }

    // delete Object from Database
    @PutMapping("/admin/objekt/loeschen/{objektID}")
    public String removeObject(@PathVariable Long objektID, Model model) {
        try {
            objectRepository.deleteByObjectID(objektID);
            return "redirect:/admin/home";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error";
        }
    }

    // Returns the structure of an already saved form
    @GetMapping("/admin/meldeformulare/struktur/{name}")
    public String showForm(@PathVariable String name, Model model) {
        /*
         * Optional<Form> maybeForm = formRepository.findByName(name);
         * if (maybeForm.isPresent()){
         * Form form = maybeForm.get();
         * model.addAttribute("form", form);
         * return "overview";
         * } else {
         * model.addAttribute("error", "Model konnte nicht gefunden werden");
         * return "error";
         * }
         */
        // example data for the web frontend to test
        List<String> attributeNames = new ArrayList<>();
        attributeNames.add("Erstes Attribut");
        attributeNames.add("Zweites Attribut");
        attributeNames.add("Drittes Attribut");
        List<String> row1 = new ArrayList<>();
        List<String> row2 = new ArrayList<>();
        List<List<String>> columns = new ArrayList<>();
        row1.add("Zeile 1");
        row1.add("Zeile 1");
        row1.add("Zeile 1");
        row2.add("Zeile 2");
        row2.add("Zeile 2");
        row2.add("Zeile 2");
        columns.add(row1);
        columns.add(row2);
        model.addAttribute("attributes", attributeNames);
        model.addAttribute("items", columns);
        return "overview";
    }

    // Returns the UI to create a user
    @GetMapping("/admin/user-anlegen")
    public String createAccountGet(Model model) {
        return "create-user";
    }

    // Saves the user in the DB, if user doesn't already exist
    @PostMapping("/admin/user-anlegen")
    public String createAccountPost(@RequestBody User user, Model model) {
        Optional<User> maybeUser = userRepository.findByUserId(user.getUserId());
        if (maybeUser.isEmpty()) {
            userRepository.save(user);
            return "redirect:/admin/home";
        } else {
            model.addAttribute("error", "User existiert bereits");
            return "error";
        }
    }
}
