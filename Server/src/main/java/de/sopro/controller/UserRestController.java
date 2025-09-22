package de.sopro.controller;

import de.sopro.model.DataObject;
import de.sopro.model.User;
import de.sopro.repository.FormRepository;
import de.sopro.repository.NotificationboxRepository;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import de.sopro.model.DataObject;

import java.util.ArrayList;
import java.util.List;

@RestController
public class UserRestController {


    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    @Autowired
    NotificationboxRepository notificationboxRepository;

    @Autowired
    UserRepository userRepository;

    // Returns the user homepage for the app
    @GetMapping("/api/user/home")
    public String userHomepage(Model model) {
        return "homepage";
    }

    // Returns a list of all forms for the app
    @GetMapping("/api/user/meldeformulare")
    public String listOfForms(Model model) {
        model.addAttribute("forms", formRepository.findAll());
        return "list";
    }

    /* Funktioniert noch nicht, da Repository noch fehlerhaft
    // Returns the page to fill a form fot the app
    @GetMapping("/api/user/meldeformulare/{name}")
    public String findbyName(@RequestParam String name, Model model) {
        model.addAttribute("form", formRepository.findByName(name));
        return "user-form";
    }
    */

    // User sends object and backend saves
    @PostMapping("/user/meldeformulare/{name}")
    public String sendObject(@RequestBody DataObject dataObject, @RequestParam String name, Model model) {
        objectRepository.save(dataObject);
        return "homepage";
    }


    /* Funktioniert noch nicht, da Repository noch fehlerhaft
    // Returns the notificationbox of the user for the app
    @GetMapping("/api/user/postfach")
    public String userNotificationBox(@RequestBody User user, Model model) {
        model.addAttribute("notifications", notificationboxRepository.findByUserId(user.getUserId()));
        return "inbox";
    }


    Funktioniert noch nicht, da Repository noch fehlerhaft
    // Returns all objects of the user of an specific form for the app
    @GetMapping("/api/user/meldeformular/{name}/objekte/eigene")
    public String ownObjects(@RequestBody User user, @RequestBody String name, Model model) {
        List<DataObject> userObjects = objectRepository.findByUserId(user.getUserId());
        List<DataObject> userFormObjects = new ArrayList<>();
        for (DataObject dataObject : userObjects) {
            if (dataObject.getForm == name) {
                userFormObjects.add(dataObject);
            }
        }
        model.addAttribute("objects", userFormObjects);
        return "overview";
    }
     */

    // Returns all released objects of an specific form for the app
    // Jan möchte: alle Objekte, ohne Angabe des Meldeformulars
    @GetMapping("/api/user/objekte/oeffentlich")
    public String releasedObjects(Model model){
        // example json data for app to test
        String json = """
                [
                  {
                    "dataObjectId": 1,
                    "userName": "Hans",
                    "form": {
                      "formId": 1,
                      "formName": "Hund",
                      "description": "Ein Hund",
                      "attributeList": [
                        { "name": "Name", "required": true },
                        { "name": "Alter", "required": true }
                      ]
                    },
                    "values": [
                      { "key": "Name", "value": "Bello" },
                      { "key": "Alter", "value": 5 }
                    ]
                  },
                  {
                    "dataObjectId": 2,
                    "userName": "Peter",
                    "form": {
                      "formId": 1,
                      "formName": "Hund",
                      "description": "Ein Hund",
                      "attributeList": [
                        { "name": "Name", "required": true },
                        { "name": "Alter", "required": true }
                      ]
                    },
                    "values": [
                      { "key": "Name", "value": "Max" },
                      { "key": "Alter", "value": 7 }
                    ]
                  }
                ]
                """;
        return json;
        //model.addAttribute("objects", objectRepository.findByForm(name));
        //return "overview";
    }

    // Returns the login page for the app
    @GetMapping("/api/login")
    public String loginMask(Model model) {
        return "login";
    }

    /*
     * Braucht man anscheinend wegen Security Klassen nicht
     * // User sends his login data to the backend and it returns the homepage
     * 
     * @PostMapping("/api/login")
     * public String loginUser(Model model){
     * return ""
     * }
     */

    // Returns the register page for the app
    @GetMapping("/api/registrieren")
    public String registerMask(Model model) {
        return "register";
    }

    /*
     * Braucht man anscheinend wegen Security Klassen nicht
     * 
     * @PostMapping("/api/registrieren")
     * public String registerUser(Model model){
     * return
     * }
     */


    // Returns the page to fill a revision for the app
    @GetMapping("/api/user/objekt/{objektID}/revision")
    public String fillRevision(@RequestParam Long objektID, Model model) {
        model.addAttribute("object", objectRepository.findById(objektID));
        return "user-form";
    }

    /* Funktioniert noch nicht
    // User send the revision and backend updates his DB
    @PutMapping("/user/objekt/revision/{objektID}")
    public String sendRevision(@RequestBody DataObject dataObject, @RequestParam Long objektID, Model model) {
        objectRepository.deleteById(objektID);
        objectRepository.save(dataObject);
        // Sending the saved data back to user
        model.addAttribute("object", objectRepository.findById(dataObject.getId()));
        return "user-form";
    }


    Funktioniert noch nicht
    // Returns the page of the user settings for the app
    @GetMapping("/api/user/settings")
    public String userSettingsGet(@RequestBody User user, Model model) {
        model.addAttribute("user", userRepository.findById(user.getUserId()));
        return "settings";
    }


    /*
     * Still not clear how to implement this in the DB
     * 
     * @PostMapping("/user/settings")
     * public String userSettingsPost(Model model){
     * return
     * }
     */
}
