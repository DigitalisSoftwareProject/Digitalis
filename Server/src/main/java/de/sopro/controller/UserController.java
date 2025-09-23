package de.sopro.controller;

import de.sopro.model.*;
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
import java.util.Date;
import java.util.List;

@Controller
public class UserController {

<<<<<<< HEAD
    
    @Autowired
    FormRepository formRepository;
     
    @Autowired
    ObjectRepository objectRepository;
    
    @Autowired
    NotificationboxRepository notificationboxRepository;
    
    @Autowired
    UserRepository userRepository;
    
     // Returns the homepage of the user
     @GetMapping("/user/home")
     public String userHomepage(Model model) {
         return "homepage";
     }
      
     // Returns a list of all forms
     @GetMapping("/user/meldeformulare")
     public String listForm(Model model) {
        model.addAttribute("forms", formRepository.findAll());
        return "list";
     }
    
=======
    /*
     * @Autowired
     * FormRepository formRepository;
     * 
     * @Autowired
     * ObjectRepository objectRepository;
     * 
     * @Autowired
     * NotificationboxRepository notificationboxRepository;
     * 
     * @Autowired
     * UserRepository userRepository;
     * 
     * // Returns the homepage of the user
     * 
     * @GetMapping("/user/home")
     * public String userHomepage(Model model) {
     * return "homepage";
     * }
     * 
     * // Returns a list of all forms
     * 
     * @GetMapping("/user/meldeformulare")
     * public String listForm(Model model) {
     * model.addAttribute("forms", formRepository.findAll());
     * return "list";
     * }
     */
>>>>>>> 3e570733b72eda93d4a8e7aed5be2d7f4052022e

    // Returns the page to fill a specific form
    @GetMapping("/user/meldeformulare/{name}")
    public String fillForm(@RequestParam String name, Model model) {
        // model.addAttribute("form", formRepository.findByName(name));
        // example data for the web frontend to test
        String formName = name;
        List<ExampleAttribute> attributeList = new ArrayList<>();
        ExampleAttribute attribute1 = new ExampleAttribute("Attribute 1", "Int", true);
        ExampleAttribute attribute2 = new ExampleAttribute("Attribute 2", "String", false);
        attributeList.add(attribute1);
        attributeList.add(attribute2);
        List<ExampleTrigger> triggerList = new ArrayList<>();
        ExampleTrigger trigger1 = new ExampleTrigger(Conditiontype.EQUAL, "Testwert", Action.NOTIFICATION);
        ExampleTrigger trigger2 = new ExampleTrigger(Conditiontype.EQUAL, "50", Action.REJECTION);
        triggerList.add(trigger1);
        triggerList.add(trigger2);
        model.addAttribute("name", formName);
        model.addAttribute("attributes", attributeList);
        model.addAttribute("trigger", triggerList);
        return "user-form";
    }

    /*
     * This is already implemented in the UserRestController
     * // User sends the object and backend saves it in the DB
     * 
     * @PostMapping("/user/meldeformulare/{name}")
     * public String sendObject(@RequestBody Oobject object, @RequestParam String
     * name, Model model){
     * objectRepository.save(object);
     * return "homepage";
     * }
     */

    /*
     * This is already implemented in the UserRestController
     * // User sends the object and backend saves it in the DB
     * 
     * @PostMapping("/user/meldeformulare/{name}")
     * public String sendObject(@RequestBody Oobject object, @RequestParam String
     * name, Model model){
     * objectRepository.save(object);
     * return "homepage";
     * }
     * 
     * 
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Returns the notificationbox of the user
     * 
     * @GetMapping("/user/postfach")
     * public String userNotificationBox(@RequestParam User user, Model model) {
     * model.addAttribute("notifications",
     * notificationboxRepository.findByUserId(user.getUserId()));
     * return "inbox";
     * }
     * 
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Returns all own objects of an specific form
     * 
     * @GetMapping("/user/meldeformular/{name}/objekte/eigene")
     * public String ownObjects(@RequestParam String name, @RequestBody User user,
     * Model model) {
     * List<DataObject> userObjects =
     * objectRepository.findByUserId(user.getUserId());
     * List<DataObject> userFormObjects = new ArrayList<>();
     * for (DataObject dataObject : userObjects) {
     * if (dataObject.getForm == name) {
     * userFormObjects.add(dataObject);
     * }
     * }
     * model.addAttribute("objects", userFormObjects);
     * return "overview";
     * }
     * 
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Returns a list of a specific form of all released objects
     * 
     * @GetMapping("/user/meldeformular/{name}/objekte/öffentlich")
     * public String releasedObjects(@RequestParam String name, Model model) {
     * model.addAttribute("objects", objectRepository.findByForm(name));
     * return "overview";
     * }
     * 
     * 
     * Funktioniert noch nicht, da Repository noch fehlerhaft
     * // Returns the page to fill a revision
     * 
     * @GetMapping("/user/objekt/{objektID}/revision")
     * public String fillRevision(@RequestParam Long objektID, Model model) {
     * model.addAttribute("object", objectRepository.findById(objektID));
     * return "user-form";
     * }
     * 
     * 
     * 
     * /* Already implemented in the UserRestController
     * // User sends the revision and backend updates the DB
     * 
     * @PutMapping("/user/objekt/revision/{objektID}")
     * public String sendRevision(@RequestBody Object object, @RequestParam Long
     * objektID, Model model){
     * objectRepository.deleteById(objektID);
     * objectRepository.save(object);
     * // Sending the saved data back to user
     * model.addAttribute("object", objectRepository.findById(object.getId()));
     * return "user-form";
     * }
     * 
     */
    // Returns the page of the user settings
    @GetMapping("/user/einstellungen")
    public String userSettingsGet(@RequestBody User user, Model model) {
        // model.addAttribute("user", userRepository.findById(user.getUserId()));
        // example data for web frontend to test
        Date birthDate = new Date(2000, 01, 01);
        ExampleUser testUser = new ExampleUser(1L, "testbenutzer", "Lorenor", "Zorro", "Teststraße 1, 12345 Testort",
                birthDate);
        model.addAttribute("user", testUser);
        return "settings";
    }

}
