package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.FormRepository;
import de.sopro.repository.NotificationboxRepository;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import de.sopro.model.DataObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
public class UserController {
 
    @Autowired
    FormRepository formRepository;
     
    @Autowired
    ObjectRepository objectRepository;
    
    @Autowired
    NotificationboxRepository notificationboxRepository;
    
    @Autowired
    UserRepository userRepository;

    public List<HomepageObjects> allForms(String link){
        List<HomepageObjects> formList = new ArrayList<>();
        List<Form> formRepoList = (List<Form>) formRepository.findAll();
        for (Form form : formRepoList) {
            String newlink = link + form.getName();
            formList.add(new HomepageObjects(newlink, form.getName()));
        }
        return formList;
    }

    // Returns the homepage of the user
    @GetMapping("/user/home")
    public String userHomepage(Model model) {
        // Three Objects to display the three buttons on the admin homepage
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/user/meldeformulare",
                "Meldeformular einreichen"));
        // WICHTIG: KLÄRE, OB ALLE OBJEKTE ODER OBJEKTE PRO MELDEFORMULAR. FALLS PRO
        // MELDEFORMULAR
        // BRAUCHT MAN NOCH EINE ZUSÄTZLICHE URL, DIE ZWISCHENGESCHALTET WIRD!
        homepageObjectsList.add(new HomepageObjects("/user/objekte/meldeformulare",
                "öffentliche Objekte einsehen"));
        homepageObjectsList.add(new HomepageObjects("/user/eigeneobjekte/meldeformulare",
                "eigene Objekte einsehen"));
        model.addAttribute("items", homepageObjectsList);
        return "homepage";
    }

    @GetMapping("/user/objekte/meldeformulare")
    public String objectListForm(Model model) {
        // list of forms with name attribute
        List<HomepageObjects> formList = new ArrayList<>();
        List<Form> formRepoList = (List<Form>) formRepository.findAll();
        for (Form form : formRepoList) {
            String link = "/user/meldeformular/" + form.getName() + "/objekte/eigene";
            formList.add(new HomepageObjects(link, form.getName()));
        }
        model.addAttribute("items", formList);
        return "list";
    }

    // Returns a list of all forms
    @GetMapping("/user/meldeformulare")
    public String listForm(Model model) {
        List<HomepageObjects> websiteObjects = allForms("/user/meldeformulare/");
        model.addAttribute("items", websiteObjects);
        return "list";
    }
    
    // Returns the page to fill a specific form
    @GetMapping("/user/meldeformulare/{name}")
    public String fillForm(@PathVariable String name, Model model) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()){
            Form form = maybeForm.get();
            model.addAttribute("form", form);
            return "user-form";
        } else {
            model.addAttribute("error", "Meldeformular konnte nicht gefunden werden");
            return "error";
        }
        /*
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
         */
    }

    // Returns the notificationbox of the user
    @GetMapping("/user/postfach")
    public String userNotificationBox(Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> maybeUser = userRepository.findByUsername(username);
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();
            Optional<List<UserNotification>> maybeNotifications = notificationboxRepository.findByGeneralUser(user);
            if (maybeNotifications.isPresent()) {
                List<UserNotification> userNotificationList = maybeNotifications.get();
                model.addAttribute("notifications", userNotificationList);
                return "overview";
            } else {
                model.addAttribute("notifications", "Es gibt keine Nachrichten");
                return "overview";
            }
        } else {
            model.addAttribute("error", "Es gab Probleme beim Usertoken");
            return "error";
        }
    }

    // Returns all own objects of an specific form
    @GetMapping("/user/meldeformular/{name}/objekte/eigene")
    public String ownObjects(@PathVariable String name, Authentication authentication, Model model) {
        String username = authentication.getName();
        Optional<User> maybeUser = userRepository.findByUsername(username);
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();
            Optional<List<DataObject>> maybeUserObjects = objectRepository.findByUser(user);
            if (maybeUserObjects.isPresent()) {
                List<DataObject> userObjects = maybeUserObjects.get();
                List<DataObject> userFormObjects = new ArrayList<>();
                for (DataObject dataObject : userObjects) {
                    if (name.equals(dataObject.getForm().getName())) {
                        userFormObjects.add(dataObject);
                    }
                }
                model.addAttribute("objects", userFormObjects);
                return "overview";
            } else {
                model.addAttribute("objects", "Keine eigenen Objekte");
                return "overview";
            }
        } else {
            model.addAttribute("error", "Es gab einen Fehler beim Usertoken");
            return "error";
        }
    }

    // Returns a list of a specific form of all released objects
    @GetMapping("/user/meldeformular/{name}/objekte/oeffentlich")
    public String releasedObjects(@PathVariable String name, Model model) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            Optional<List<DataObject>> maybeObjects = objectRepository.findByForm(form);
            if (maybeObjects.isPresent()) {
                List<DataObject> dataObjectList = maybeObjects.get();
                model.addAttribute("objects", dataObjectList);
                return "overview";
            } else {
                model.addAttribute("objects", "Es gibt keine Objekte");
                return "overview";
            }
        } else {
            model.addAttribute("error", "Formular konnte nicht gefunden werden");
            return "error";
        }
    }

    // Returns the page to fill a revision
    @GetMapping("/user/objekt/{objektID}/revision")
    public String fillRevision(@PathVariable Long objektID, Model model) {
        Optional<DataObject> maybeObject = objectRepository.findById(objektID);
        if (maybeObject.isPresent()) {
            DataObject dataObject = maybeObject.get();
            model.addAttribute("object", dataObject);
            return "user-form";
        } else {
            model.addAttribute("error", "Objekt konnte nicht gefunden werden");
            return "error";
        }
    }

    // Returns the page of the user settings
    @GetMapping("/user/einstellungen")
    public String userSettingsGet(Authentication authentication, Model model) {
        /*
         * String username = authentication.getName();
         * Optional<User> maybeUser = userRepository.findByUsername(username);
         * if (maybeUser.isPresent()){
         * User user = maybeUser.get();
         * model.addAttribute("user", user);
         * return "settings";
         * } else {
         * model.addAttribute("error", "Etwas ist beim Usertoken schief gelaufen");
         * return "error";
         * }
         */
        // example data for web frontend to test
        Date birthDate = java.sql.Date.valueOf(LocalDate.of(2000, 1, 1));
        ExampleUser testUser = new ExampleUser(1L, "testbenutzer", "Lorenor", "Zorro", "Teststraße 1, 12345 Testort",
                birthDate);
        model.addAttribute("user", testUser);
        return "settings";
    }
}
