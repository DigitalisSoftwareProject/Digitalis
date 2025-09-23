package de.sopro.controller;

import de.sopro.model.HomepageObjects;
import de.sopro.model.User;
import de.sopro.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import de.sopro.model.Form;
import de.sopro.model.HomepageObjects;
import de.sopro.model.DataObject;

import java.util.ArrayList;
import java.util.List;

@Controller
public class AdminController {

<<<<<<< HEAD
    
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


=======
    /*
     * @Autowired
     * NotificationboxRepository notificationboxRepository;
     * 
     * @Autowired
     * AdminRepository adminRepository;
     * 
     * @Autowired
     * FormRepository formRepository;
     * 
     * @Autowired
     * ObjectRepository objectRepository;
     * 
     * @Autowired
     * UserRepository userRepository;
     * 
     * 
     */
>>>>>>> 3e570733b72eda93d4a8e7aed5be2d7f4052022e

    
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

<<<<<<< HEAD

        @GetMapping("/admin/meldeformulare/konfigurieren")
=======
    @GetMapping("/admin/meldeformulare/konfigurieren")
>>>>>>> 3e570733b72eda93d4a8e7aed5be2d7f4052022e
    public String configureForm(Model model) {
        return "create-form";
    }

    /*
     * @PostMapping("/admin/meldeformulare/new")
     * public String releaseForm(Model model){
     * return ""
     * }
     */

    // Returns a list of all forms to choose one for objectrelease
    @GetMapping("/admin/objektfreigabe")
    public String allForms(Model model) {
        // Example data for the web frontend to test html
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/testlink1", "Formular 1"));
        homepageObjectsList.add(new HomepageObjects("/testlink2", "Formular 2"));
        homepageObjectsList.add(new HomepageObjects("/testlink3", "Formular 3"));
        model.addAttribute("items", homepageObjectsList);
        return "list";
    }

    /*
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Get page with all notifications for the admin
     * 
     * @GetMapping("/admin/{userID}/postfach")
     * public String adminNotificationBox(@RequestParam Long userID, Model model) {
     * model.addAttribute(notificationboxRepository.findById(userID));
     * return "inbox";
     * }
     */

    // Get page for importing a form
    @GetMapping("/admin/meldeformulare/import")
    public String formImportGet(Model model) {
        return "import-form";
    }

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
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Changes the status of an object
     * 
     * @PutMapping("/admin/objekt/status-ändern/{objektID}")
     * public String changeObjectStatus(@RequestParam Long objektID, @RequestParam
     * String status, Model model) {
     * objectRepository.changeStatus(objektID, status);
     * return "homepage";
     * }
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // delete Object from Database
     * 
     * @PutMapping("/admin/objekt/loeschen/{objektID}")
     * public String removeObject(@RequestParam Long objektID, Model model) {
     * objectRepository.deleteById(objektID);
     * return "homepage";
     * }
     */

    // Returns the structure of an already saved form
    @GetMapping("/admin/meldeformulare/struktur/{name}")
    public String showForm(@RequestParam String name, Model model) {
        // model.addAttribute("formvalues", formRepository.findByName(name));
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

    /*
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Saves the user in the DB, if user doesn't already exist
     * 
     * @PostMapping("/admin/user-anlegen")
     * public String createAccountPost(@RequestBody User user, Model model) {
     * if (userRepository.findById(user.getUserId()).isEmpty()) {
     * userRepository.save(user);
     * }
     * return "homepage";
     * }
     */
<<<<<<< HEAD

    

=======
>>>>>>> 3e570733b72eda93d4a8e7aed5be2d7f4052022e
}
