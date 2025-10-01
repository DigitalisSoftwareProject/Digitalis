package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.*;
import de.sopro.service.XMLFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;
//import de.sopro.service.*;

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
    public List<List<String>> tableOfObjects(Status status, String name, List<String> col) {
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
                            if(objectAttribute.getAttributevalue() == null){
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


    // Returns the homepage for the admin
    @GetMapping("/admin/home")
    public String adminHomepage(Model model) {
        // Three Objects to display the three buttons on the admin homepage
        List<HomepageObjects> homepageObjectsList = new ArrayList<>();
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare/konfigurieren",
                "neues Meldeformular konfigurieren"));
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare/veroeffentlichteobjekte",
                "veröffentlichte Objekte einsehen"));
        homepageObjectsList.add(new HomepageObjects("/admin/formular-export",
                "Meldeformular exportieren"));
        homepageObjectsList.add(new HomepageObjects("/admin/meldeformulare/import",
                "Meldeformular importieren"));
        model.addAttribute("items", homepageObjectsList);
        model.addAttribute("role", "admin");
        return "homepage";
    }

    // returns the html page to configure a form
    @GetMapping("/admin/meldeformulare/konfigurieren")
    public String configureForm(Model model) {
        return "create-form";
    }

    // admin sends his new configured form to the backend to save it in the DB
    @PostMapping(value = "/admin/meldeformulare/new", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> releaseForm(@RequestBody Form form) {
        try {
            /*
            System.out.println("=== RECEIVED FORM DTO ===");
            System.out.println("Name: " + formDTO.getName());
            System.out.println("Description: " + formDTO.getDescription());
            System.out.println("Attributes count: " + formDTO.getAttributes().size());
            // DTO in Entity umwandeln
            Form form = new Form();
            form.setName(formDTO.getName());
            form.setDescription(formDTO.getDescription());

            List<Attribute> attributes = new ArrayList<>();
            for (AttributeDTOJSON attrDTO : formDTO.getAttributes()) {
                Attribute attr = new Attribute();
                attr.setName(attrDTO.getName());
                attr.setRequired(attrDTO.getRequired());
                attr.setAttributeType(AttributeType.valueOf(attrDTO.getAttributeType()));
                attr.setForm(form);

                // Trigger hinzufügen falls vorhanden
                List<Trigger> triggers = new ArrayList<>();
                for (TriggerDTO trigDTO : attrDTO.getTrigger()) {
                    Trigger trigger = new Trigger();
                    trigger.setConditiontype(Conditiontype.valueOf(trigDTO.getConditiontype()));
                    trigger.setRightCondition(trigDTO.getRightCondition());
                    trigger.setAction(Action.valueOf(trigDTO.getAction()));
                    trigger.setAttribute(attr);
                    triggers.add(trigger);
                }
                attr.setTrigger(triggers);
                attributes.add(attr);
            }
            form.setAttributes(attributes);
             */
            System.out.println("Received form: " + form.getName());

            Optional<Form> maybeForm = formRepository.findByName(form.getName());
            if (maybeForm.isEmpty()) {
                formRepository.save(form);
                return ResponseEntity.ok("Formular erfolgreich gespeichert");
            } else {
                return ResponseEntity.badRequest().body("Formular gibt es bereits");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Formular konnte nicht gespeichert werden");
        }
    }

    // Returns a list of all forms to choose one for object release
    @GetMapping("/admin/meldeformulare/veroeffentlichteobjekte")
    public String allFormsReleasedObjects(Model model) {
        List<HomepageObjects> websiteObjects = allForms("/admin/meldeformulare/veroeffentlichteobjekte/");
        model.addAttribute("items", websiteObjects);
        return "list";
    }

    // Shows a table of all objects with their attributes that are released
    @GetMapping("/admin/meldeformulare/veroeffentlichteobjekte/{name}")
    public String releasedObjectOfForm(@PathVariable String name, Model model){
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            // Frontend needs an attriute description for the table
            List<String> strings = new ArrayList<>();
            strings.add("Objekt-ID"); strings.add("Erstelldatum"); strings.add("User-ID");
            List<Attribute> attributes = form.getAttributes();
            for (Attribute attribute : attributes){
                strings.add(attribute.getName());
            }
            model.addAttribute("attributes", strings);
            // Frontend needs a 2D-List: first rows (all objects), then columns (object attributes)
            List<List<String>> objects = tableOfObjects(Status.RELEASED, name, strings);
            if (objects != null) {
                model.addAttribute("items", objects);
                List<String> actions = new ArrayList<>();
                actions.add("delete");
                model.addAttribute("action",actions);
                return "overview";
            } else {
                model.addAttribute("error", "Ein Fehler bei der Suche nach dem Formular oder Objekten ist aufgetreten");
                return "error";
            }
                /* NOT NEEDED; WRONG IMPLEMENTATION
                List<HomepageObjects> websiteObjects = new ArrayList<>();
                for (DataObject dataObject : dataObjectList) {
                    if (dataObject.getStatus() == Status.RELEASED) {
                        String link = "/admin/meldeformulare/veroeffentlichteobjekte/{name}/" + dataObject.getObjectID();
                        websiteObjects.add(new HomepageObjects(link, dataObject.getObjectID().toString()));
                    }
                }
                model.addAttribute("items", websiteObjects);
                return "list";
                 */
        } else {
            model.addAttribute("error", "Formular konnte nicht gefunden werden");
            return "error";
        }
    }

    /* Anderer API Call
    // Show dataobjects to
    @GetMapping("/admin/objektfreigabe/meldeformular/{name}")
    public String showObjectofForm(@PathVariable String name, Model model) {
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            Optional<List<DataObject>> maybeDataObjectList = objectRepository.findByForm(form);
            if (maybeDataObjectList.isPresent()){
                List<DataObject> dataObjectList = maybeDataObjectList.get();
                List<HomepageObjects> websiteObjects = new ArrayList<>();
                for (DataObject dataObject : dataObjectList) {
                    if (dataObject.getStatus() != Status.RELEASED) {
                        // String for Put Request to change status
                        String link = "/admin/objekt/status-ändern/" + dataObject.getObjectID().toString();
                        websiteObjects.add(new HomepageObjects(link, dataObject.getObjectID().toString()));
                    }
                }
                model.addAttribute("items", websiteObjects);
                return "list";
            }
        }
        return "list";
    }
     */

    // Get page with all notifications for the admin and objects to accept, deny and release
    @GetMapping("/admin/postfach")
    public String adminNotificationBox(Authentication authentication, Model model) {
        List<HomepageObjects> websiteObjects = allForms("/admin/postfach/");
        // show only those forms that contain objects that are still open
        List<HomepageObjects> newWebsiteObjects = new ArrayList<>();
        for (HomepageObjects homepageObjects : websiteObjects){
            Optional<Form> maybeForm = formRepository.findByName(homepageObjects.getName());
            if (maybeForm.isPresent()){
                Form form = maybeForm.get();
                Optional<List<DataObject>> maybeDataObjectList = objectRepository.findByForm(form);
                if (maybeDataObjectList.isPresent()){
                    List<DataObject> dataObjectList = maybeDataObjectList.get();
                    for (DataObject dataObject : dataObjectList){
                        if (dataObject.getStatus() == Status.OPEN){
                            newWebsiteObjects.add(homepageObjects);
                            break;
                        }
                    }
                }
            }
        }
        model.addAttribute("items", newWebsiteObjects);
        return "list";
        /*
        // Alte Implementierung mithilfe von notifications => überlege neue Strategie
        String username = authentication.getName();
        Optional<Admin> maybeAdmin = adminRepository.findByUsername(username);
        if (maybeAdmin.isPresent()) {
            Admin admin = maybeAdmin.get();
            Optional<List<UserNotification>> maybeNotifications = notificationboxRepository.findByGeneralUser(admin);
            if (maybeNotifications.isPresent()) {
                List<UserNotification> notifications = maybeNotifications.get();
                model.addAttribute("notifications", notifications);
                return "inbox";
            } else {
                model.addAttribute("notifications", "Es gibt keine Nachrichten");
                return "inbox";
            }
        } else {
            model.addAttribute("error", "Es gab Probleme mit dem Admin Token");
            return "error";
        }
         */

    }

    @GetMapping("/admin/postfach/{name}")
    public String allOpenObjects(@PathVariable String name, Model model){
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            // Frontend needs an attriute description for the table
            List<String> strings = new ArrayList<>();
            strings.add("Objekt-ID"); strings.add("Erstelldatum"); strings.add("User-ID");
            List<Attribute> attributes = form.getAttributes();
            for (Attribute attribute : attributes){
                strings.add(attribute.getName());
            }
            model.addAttribute("attributes", strings);
            // Frontend needs a 2D-List: first rows (all objects), then columns (object attributes)
            List<List<String>> objects = tableOfObjects(Status.OPEN, name, strings);
            if (objects != null) {
                model.addAttribute("items", objects);
                List<String> actions = new ArrayList<>();
                actions.add("reject"); actions.add("accept"); actions.add("publish");
                model.addAttribute("action",actions);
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

    // Get page for importing a form
    @GetMapping("/admin/meldeformulare/import")
    public String formImportGet(Model model) {
        return "import-form";
    }

    // XML-Stuff

    private final XMLFormat xmlFormat;


    public AdminController(XMLFormat xmlFormat) {
        this.xmlFormat = xmlFormat;
    }


    // Importing the new form.

    @PostMapping("/admin/meldeformulare/import")
    // call Service
    public ResponseEntity<Long> formImportPost(@RequestBody String xml) { // raw Text from Spring via @RequestBody
        var saved = xmlFormat.saveForm(xml); // saves in DB
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.getFormId());
    }



    // List of forms to choose for export
    @GetMapping("/admin/formular-export")
    public String listOfFormsExport(Model model){
        List<HomepageObjects> websiteObjects = allForms("/admin/formular-export/");
        model.addAttribute("items", websiteObjects);
        return "list";
    }


    // Export existing form into an xml-schema
    @GetMapping(value = "/admin/formular-export/{name}", produces = MediaType.APPLICATION_XML_VALUE) // read & export
    @ResponseBody // http-response for @Controller

    public ResponseEntity<byte[]> formExportById(@PathVariable String name) { // methode-param: name and String = XML
        Optional<Form> maybeForm = formRepository.findByName(name);
        if (maybeForm.isPresent()) {// Form is available
            // fetch Object from DB, convert to XML and gives XML-String back.
            try {
                Form form = maybeForm.get();
                Long id = form.getFormId();
                String xml = xmlFormat.createXML(id);
                // Byte-Array aus dem String machen
                byte[] xmlBytes = xml.getBytes(StandardCharsets.UTF_8);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_XML);
                headers.setContentDisposition(
                        ContentDisposition.attachment()
                                .filename(name + ".xml", StandardCharsets.UTF_8) // z. B. "Bikebrennen.xml"
                                .build()
                );
                //return ResponseEntity.ok(xml);// 200 ok answer
                return new ResponseEntity<>(xmlBytes, headers, HttpStatus.OK);

                // error with xmlMapper etc. 500 Internal Error
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(("Fehler beim XML-Umwandeln:" + e.getMessage()).getBytes(StandardCharsets.UTF_8));
            }

        } else // Form was not found maybeForm.isEmpty()

        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(("Das Formular \"" + name + "\" wurde nicht gefunden.").getBytes());
        }

    }

    // Funktioniert nicht mehr
    /*
     * public String formImportPost(@RequestBody XMLFormat xmlFile, Model model) {
     * xmlFile.saveInDB();
     * return "homepage";
     * }
     */

    /*
     * @PutMapping("/admin/formular-export/{name}",)
     * 
     * @ResponseBody
     * public String formExport(@RequestParam String name, Model model) {
     * List<Form> formList = formRepository.findByName(name);
     * for (Form form : formList) {
     * XMLFormat xmlFile = exportToXML(form);
     * }
     * return xmlFile;
     * }
     */

    // Changes the status of an object
    @PutMapping(value = "/admin/objekt/status-ändern/{objektID}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Void> changeObjectStatus(@PathVariable Long objektID,
            @RequestBody Status status) {
        try {
            Optional<DataObject> maybeObject = objectRepository.findById(objektID);
            if (maybeObject.isPresent()) {
                DataObject object = maybeObject.get();
                object.setStatus(status);
                objectRepository.save(object);
                // Create a Notification to the user that the status of his object has changed
                UserNotification userNotification = new UserNotification();
                userNotification.setDataObject(object);
                userNotification.setContent("Status geändert");
                userNotification.setRead(false);
                userNotification.setGeneralUser(object.getUser());
                notificationboxRepository.save(userNotification);
                return ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create("/admin/home")).build();
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // delete Object from Database
    @PutMapping("/admin/objekt/loeschen/{objektID}")
    public ResponseEntity<Void> removeObject(@PathVariable Long objektID) {
        try {
            objectRepository.deleteByObjectID(objektID);
            return ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create("/admin/home")).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /* Alt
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
     */

    // Returns the UI to create a user
    @GetMapping("/admin/user-anlegen")
    public String createAccountGet(Model model) {
        return "create-user";
    }
    /* Nicht mehr geschafft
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
     */
}
