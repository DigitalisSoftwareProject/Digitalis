package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.*;
import de.sopro.service.RevisionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.xml.crypto.Data;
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

    @Autowired
    RevisionService revisionService;

    @Autowired
    ObjectAttributeRepository objectAttributeRepository;

    public List<HomepageObjects> allForms(String link) {
        List<HomepageObjects> formList = new ArrayList<>();
        List<Form> formRepoList = (List<Form>) formRepository.findAll();
        for (Form form : formRepoList) {
            String newlink = link + form.getName();
            formList.add(new HomepageObjects(newlink, form.getName()));
        }
        return formList;
    }

    // Method to create a 2D-List of objects for a table
    public List<List<String>> tableOfObjects(Status status, String name, List<String> col) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            Optional<List<DataObject>> maybeObjects = objectRepository.findByForm(form);
            if (maybeObjects.isPresent()) {
                List<DataObject> dataObjectList = maybeObjects.get();
                // Frontend needs a 2D-List: first rows (all objects), then columns (object
                // attributes)
                List<List<String>> objects = new ArrayList<>();
                for (DataObject dataObject : dataObjectList) {
                    if (dataObject.getStatus() == status) {
                        List<String> objectattributes = new ArrayList<>();
                        objectattributes.add(dataObject.getObjectID().toString());
                        objectattributes.add(dataObject.getCreationDate().toString());
                        objectattributes.add(dataObject.getUser().getUserId().toString());
                        List<ObjectAttribute> objectAttributeList = dataObject.getObjectAttributes();
                        for (ObjectAttribute objectAttribute : objectAttributeList) {
                            if (objectAttribute.getAttributevalue() == null){
                                objectattributes.add("");
                            } else {
                                objectattributes.add(objectAttribute.getAttributevalue());
                            }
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

    public List<List<String>> tableOfOwnObjects(String formName, String username, List<String> col) {
        Optional<Form> maybeForm = formRepository.findByName(formName);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            Optional<User> maybeUser = userRepository.findByUsername(username);
            if (maybeUser.isPresent()) {
                User user = maybeUser.get();
                Optional<List<DataObject>> maybeObjects = objectRepository.findByUser(user);
                if (maybeObjects.isPresent()) {
                    List<DataObject> dataObjectList = maybeObjects.get();
                    List<DataObject> formDataObjectList = new ArrayList<>();
                    for (DataObject dataObject : dataObjectList) {
                        if (dataObject.getForm() == form) {
                            formDataObjectList.add(dataObject);
                        }
                    }
                    // Frontend needs a 2D-List: first rows (all objects), then columns (object
                    // attributes)
                    List<List<String>> objects = new ArrayList<>();
                    for (DataObject dataObject : formDataObjectList) {
                        List<String> objectattributes = new ArrayList<>();
                        objectattributes.add(dataObject.getObjectID().toString());
                        objectattributes.add(dataObject.getCreationDate().toString());
                        objectattributes.add(dataObject.getUser().getUserId().toString());
                        List<ObjectAttribute> objectAttributeList = dataObject.getObjectAttributes();
                        for (ObjectAttribute objectAttribute : objectAttributeList) {
                            if (objectAttribute.getAttributevalue() == null){
                                objectattributes.add("");
                            } else {
                                objectattributes.add(objectAttribute.getAttributevalue());
                            }
                        }
                        objects.add(objectattributes);
                    }
                    return objects;
                } else {
                    List<List<String>> objects = new ArrayList<>();
                    return objects;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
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
        model.addAttribute("role", "user");
        return "homepage";
    }

    @GetMapping("/user/objekte/meldeformulare")
    public String objectListForm(Model model) {
        List<HomepageObjects> websiteObjects = allForms("/user/meldeformular/objekte/öffentlich/");
        model.addAttribute("items", websiteObjects);
        return "list";
    }

    @GetMapping("/user/eigeneobjekte/meldeformulare")
    public String ownObjectListForm(Model model) {
        List<HomepageObjects> websiteObjects = allForms("/user/meldeformular/objekte/eigene/");
        model.addAttribute("items", websiteObjects);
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
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            model.addAttribute("title", form.getName());
            List<Attribute> attributes = form.getAttributes();
            // INNERHALB DER ATTRIBUTES SIND BEREITS DIE TRIGGER
            System.out.println(attributes.size());
            model.addAttribute("items", attributes);
            // Zusätzlicher Wert für neue userForm, der sagt ob neues Objekt oder Revision angelegt wird
            model.addAttribute("actionType", "userForm");
            return "userForm";
        } else {
            model.addAttribute("error", "Meldeformular konnte nicht gefunden werden");
            return "error";
        }
    }

    // Returns the notificationbox of the user
    @GetMapping("/user/postfach")
    public String userNotificationBox(Authentication authentication, Model model) {
        Optional<User> maybeUser = userRepository.findByUsername(authentication.getName());
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();
            Optional<List<UserNotification>> maybeUserNotificationList = notificationboxRepository.findByGeneralUser(user);
            if (maybeUserNotificationList.isPresent()){
                List<UserNotification> userNotificationList = maybeUserNotificationList.get();
                List<UserNotification> newMessages = new ArrayList<>();
                for (UserNotification userNotification : userNotificationList){
                    if (!userNotification.getRead()){
                        newMessages.add(userNotification);
                        // update message, so it will not appear in the next call
                        userNotification.setRead(true);
                        notificationboxRepository.save(userNotification);
                    }
                }
                List<String> strings = new ArrayList<>();
                strings.add("Gemeldetes Objekt");
                strings.add("Nachricht");
                strings.add("Status");
                model.addAttribute("attributes", strings);
                List<List<String>> messages = new ArrayList<>();
                for (UserNotification userNotification : newMessages){
                    List<String> row = new ArrayList<>();
                    row.add(userNotification.getDataObject().getObjectID().toString());
                    row.add(userNotification.getContent());
                    row.add(userNotification.getDataObject().getStatus().toString());
                    messages.add(row);
                }
                model.addAttribute("items", messages);
                List<String> actions = new ArrayList<>();
                model.addAttribute("action", actions);
                return "overview";
            } else {
                model.addAttribute("Notifications konnten nicht gefunden werden");
                return "error";
            }
        } else {
            model.addAttribute("User konnte nicht gefunden werden");
            return "error";
        }


        /*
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

         */
    }

    // Returns all own objects of an specific form
    @GetMapping("/user/meldeformular/objekte/eigene/{name}")
    public String ownObjects(@PathVariable String name, Authentication authentication, Model model) {
        String username = authentication.getName();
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
            List<List<String>> objects = tableOfOwnObjects(form.getName(), username, strings);
            if (objects != null) {
                System.out.println(objects.get(0));
                System.out.println(objects);
                model.addAttribute("items", objects);
                List<String> action = new ArrayList<>();
                action.add("revision");
                model.addAttribute("action", action);
                return "overview";
            } else {
                model.addAttribute("error", "Bei der Datenbank sind Fehler aufgetreten");
                return "error";
            }
        } else {
            model.addAttribute("error", "Formular konnte nicht gefunden werden");
            return "error";
        }
    }

    // Returns a list of a specific form of all released objects
    @GetMapping("/user/meldeformular/objekte/öffentlich/{name}")
    public String releasedObjects(@PathVariable String name, Model model) {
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
            // Frontend needs a 2D-List: first rows (all objects), then columns (object
            // attributes)
            List<List<String>> table = tableOfObjects(Status.RELEASED, name, strings);
            if (table != null) {
                model.addAttribute("items", table);
                List<String> actions = new ArrayList<>();
                model.addAttribute("action", actions);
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

    // Returns the page to fill a revision
    // Daniel braucht: pro Item vergangenen Wert (previousValue)
    // brauch actiontype mit Werten "revision" oder "userForm" => ÜBERARBEITE NEUES OBJEKT MELDEN!!
    @GetMapping("/user/objekt/{objektID}/revision")
    public String fillRevision(@PathVariable Long objektID, Model model) {
        Long currentObjectID;
        Optional<DataObject> maybeObject = objectRepository.findById(objektID);
        if (maybeObject.isEmpty()){
            model.addAttribute("error", "Objekt mit ID" + objektID + "konnte nicht gefunden werden.");
            return "error";
        }
        DataObject dataObject = maybeObject.get();
        //is it the current version?
        if(!dataObject.getIsCurrent()) { //is not the current version
            Optional<DataObject> currentVersion = revisionService.getCurrentVersion(dataObject.getRootID());
            if (currentVersion.isPresent()) {
                currentObjectID = currentVersion.get().getObjectID();
            } else {
                    model.addAttribute("error", "ID des neuesten Objekts nicht gefunden"); //sollte eigtl nicht passieren, wird vorher geprüft
                    return "error";
            }
        } else {
                currentObjectID = dataObject.getObjectID();
        }
        Optional<DataObject> maybeCurrentDataObject = objectRepository.findById(currentObjectID);
        if (maybeCurrentDataObject.isPresent()){
            DataObject currentDataObject = maybeCurrentDataObject.get();
            Optional<Form> maybeForm = formRepository.findByDataObject(currentDataObject);
            if (maybeForm.isPresent()) {
                Form form = maybeForm.get();
                model.addAttribute("title", form.getName());
                model.addAttribute("actionType", "revision");
                List<Attribute> attributes = form.getAttributes();
                List<RevisionWebsiteObject> revisionWebsiteObjectList = new ArrayList<>();
                // gebe neben den items auch den previousValue des Objekts an
                // Dafür neue Klasse definiert: RevisionWebsiteObject
                for (Attribute attribute : attributes) {
                    RevisionWebsiteObject revisionWebsiteObject = new RevisionWebsiteObject();
                    revisionWebsiteObject.setName(attribute.getName());
                    revisionWebsiteObject.setRequired(attribute.getRequired());
                    revisionWebsiteObject.setAttributeType(attribute.getAttributeType());
                    // Finde den alten Wert des Attributs
                    List<ObjectAttribute> objectAttributes = objectAttributeRepository.findByDataObject(currentDataObject);
                    for (ObjectAttribute objectAttribute : objectAttributes) {
                        if (objectAttribute.getName() == attribute.getName()) {
                            revisionWebsiteObject.setPreviousValue(objectAttribute.getAttributevalue());
                            break;
                        }
                    }
                    revisionWebsiteObjectList.add(revisionWebsiteObject);
                }
                model.addAttribute("items", revisionWebsiteObjectList);
                return "userForm";
            } else {
                model.addAttribute("error", "Zugehöriges Formular konnte nicht gefunden werden");
                return "error";
            }
        } else {
            model.addAttribute("error", "Aktuelles Objekt konnte nicht gefunden werden");
            return "error";
        }
    }

    /*
     * if (maybeObject.isPresent()) {
     * DataObject dataObject = maybeObject.get();
     * model.addAttribute("title", "test");
     * model.addAttribute("items", dataObject);
     * return "userForm";
     * } else {
     * model.addAttribute("error", "Objekt konnte nicht gefunden werden");
     * return "error";
     * }
     */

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
