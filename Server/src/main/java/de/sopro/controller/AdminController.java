package de.sopro.controller;

import de.sopro.model.User;
import de.sopro.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import de.sopro.model.Form;
import de.sopro.model.DataObject;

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

    @GetMapping("/admin/home")
    public String adminHomepage(Model model) {
        return "homepage";
    }

    @GetMapping("/admin/meldeformulare/konfigurieren")
    public String configureForm(Model model) {
        return "create-form";
    }

    /*
     * @PostMapping("/admin/meldeformulare/new")
     * public String releaseForm(Model model){
     * return ""
     * }
     */

    // Get page with all notifications for the admin
    @GetMapping("/admin/{userID}/postfach")
    public String adminNotificationBox(@RequestParam Long userID, Model model) {
        model.addAttribute(notificationboxRepository.findById(userID));
        return "inbox";
    }

    // Get page for importing a form
    @GetMapping("/admin/meldeformulare/import")
    public String formImportGet(Model model) {
        return "import-form";
    }

    // Importing the new form. After that the admin is sent back to the homepage
    @PostMapping("/admin/meldeformulare/import")
    public String formImportPost(@RequestBody XMLFormat xmlFile, Model model) {
        xmlFile.saveInDB();
        return "homepage";
    }

    // Export existing form into an xml-schema
    @PutMapping("/admin/formular-export/{name}")
    @ResponseBody
    public String formExport(@RequestParam String name, Model model) {
        List<Form> formList = formRepository.findByName(name);
        for (Form form : formList) {
            XMLFormat xmlFile = exportToXML(form);
        }
        return xmlFile;
    }

    // Changes the status of an object
    @PutMapping("/admin/objekt/status-ändern/{objektID}")
    public String changeObjectStatus(@RequestParam Long objektID, @RequestParam String status, Model model) {
        objectRepository.changeStatus(objektID, status);
        return "homepage";
    }

    // delete Object from Database
    @PutMapping("/admin/objekt/loeschen/{objektID}")
    public String removeObject(@RequestParam Long objektID, Model model) {
        objectRepository.deleteById(objektID);
        return "homepage";
    }

    // Returns the structure of an already saved form
    @GetMapping("/admin/meldeformulare/struktur/{name}")
    public String showForm(@RequestParam String name, Model model) {
        model.addAttribute("formvalues", formRepository.findByName(name));
        return "overview";
    }

    // Returns the UI to create an user
    @GetMapping("/admin/user-anlegen")
    public String createAccountGet(Model model) {
        return "create-user";
    }

    // Saves the user in the DB, if user doesn't already exist
    @PostMapping("/admin/user-anlegen")
    public String createAccountPost(@RequestBody User user, Model model) {
        if (userRepository.findById(user.getUserId()).isEmpty()) {
            userRepository.save(user);
        }
        return "homepage";
    }
}
