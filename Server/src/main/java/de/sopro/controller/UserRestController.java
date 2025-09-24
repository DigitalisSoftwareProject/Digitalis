package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.FormRepository;
import de.sopro.repository.NotificationboxRepository;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import de.sopro.security.JwtUtil;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import de.sopro.model.DataObject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
public class UserRestController {

  @Autowired
  PasswordEncoder passwordEncoder;

  @Autowired
  FormRepository formRepository;

  @Autowired
  ObjectRepository objectRepository;

  @Autowired
  NotificationboxRepository notificationboxRepository;

  @Autowired
  UserRepository userRepository;

  /* App baut selber Homescreen
  // Returns the user homepage for the app
  @GetMapping("/api/user/home")
  public String userHomepage(Model model) {
    return "homepage";
  }
   */

     //Braucht man anscheinend wegen Security Klassen nicht 
    //   -> aber das gilt nur für Web-Formulare nicht für Mobile-APPS mit JWT.

    // User sends his login data to the backend and it returns the homepage
    //sends a JSON-response with TOKEN ,no html.
    @PostMapping("/api/login")
    public Map<String, String> loginUser(@RequestBody GeneralUser request) {

        // Suche User in der Datenbank nach Username
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            // Passwort prüfen (BCryptPasswordEncoder)
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {

                // JWT generieren
                String token = JwtUtil.generateToken(user);

                // Token als JSON zurückgeben
                return Map.of("token", token);
            }
        }
        throw new RuntimeException("Invalid username or password");
    }

  // Returns a list of all forms for the app
  @GetMapping("/api/user/meldeformulare")
  public ResponseEntity<List<Form>> listOfForms() {
    List<Form> formList = (List<Form>) formRepository.findAll();
    return ResponseEntity.ok(formList);
  }

  // Returns the page to fill a form for the app
  @GetMapping("/api/user/meldeformulare/{name}")
  public ResponseEntity<Form> findbyName(@PathVariable String name) {
    Optional<Form> maybeForm = formRepository.findByName(name);
    if (maybeForm.isPresent()){
      Form form = maybeForm.get();
      return ResponseEntity.ok(form);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

    // User sends object and backend saves
  @PostMapping("/user/meldeformulare/{name}")
  public String sendObject(@RequestBody DataObject dataObject, @PathVariable String name) {
    try {
      objectRepository.save(dataObject);
      return "Objekt wurde gemeldet";
    } catch (Exception e){
      return "Objekt konnte nicht gemeldet werden";
    }
  }

  // Returns the notificationbox of the user for the app
  @GetMapping("/api/user/postfach")
  public ResponseEntity<List<UserNotification>> userNotificationBox(Authentication authentication) {
    String username = authentication.getName();
    Optional<User> maybeUser = userRepository.findByUsername(username);
    if (maybeUser.isPresent()){
        User user = maybeUser.get();
        Optional<List<UserNotification>> maybeNotifications = notificationboxRepository.findByGeneralUser(user);
        if (maybeNotifications.isPresent()){
          List<UserNotification> userNotificationList = maybeNotifications.get();
          return ResponseEntity.ok(userNotificationList);
        } else {
          return ResponseEntity.noContent().build();
        }
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  // Returns all objects of the user of an specific form for the app
  // Jan möchte alle eigene Objekte, nicht pro Meldeformular
  @GetMapping("/api/user/objekte/eigene")
  public ResponseEntity<List<DataObject>> ownObjects(@PathVariable String name, Authentication authentication) {
    String username = authentication.getName();
    Optional<User> maybeUser = userRepository.findByUsername(username);
    if (maybeUser.isPresent()){
      User user = maybeUser.get();
      Optional<List<DataObject>> maybeObjects = objectRepository.findByUser(user);
      if (maybeObjects.isPresent()){
          List<DataObject> dataObjectList = maybeObjects.get();
          return ResponseEntity.ok(dataObjectList);
      } else {
          return ResponseEntity.noContent().build();
      }
    } else {
          return ResponseEntity.notFound().build();
    }
  }

  // Returns all released objects of an specific form for the app
  // Jan möchte: alle Objekte, ohne Angabe des Meldeformulars
  // Muss noch geändert werden auf ResponseEntity<List<DataObject>>
  @GetMapping("/api/user/objekte/oeffentlich")
  public String releasedObjects() {
    /*
    List<DataObject> dataObjectList = (List<DataObject>) objectRepository.findAll();
    List<DataObject> releasedObjects = new ArrayList<>();
    for (DataObject dataObject : dataObjectList){
        if (dataObject.getStatus()==Status.RELEASED){
            releasedObjects.add(dataObject);
        }
    }
    return ResponseEntity.ok(releasedObjects);
    */
    // example data for app to test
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
    // model.addAttribute("objects", objectRepository.findByForm(name));
    // return "overview";
  }

  /* App baut selber Oberfläche
  // Returns the login page for the app
  @GetMapping("/api/login")
  public String loginMask() {
    return "login";
  }
   */

  /* App baut selber Oberfläche
  // Returns the register page for the app
  @GetMapping("/api/registrieren")
  public String registerMask(Model model) {
    return "register";
  }
   */

  // Returns the data of an object to fill a revision for the app
  @GetMapping("/api/user/objekt/{objektID}/revision")
  public ResponseEntity<DataObject> fillRevision(@PathVariable Long objektID) {
    Optional<DataObject> maybeObject = objectRepository.findById(objektID);
    if (maybeObject.isPresent()){
        DataObject dataObject = maybeObject.get();
        return ResponseEntity.ok(dataObject);
    } else {
        return ResponseEntity.notFound().build();
    }
  }

  // User send the revision and backend updates his DB
  @PutMapping("/user/objekt/revision/{objektID}")
  public String sendRevision(@RequestBody DataObject dataObject, @RequestParam Long objektID) {
    try{
      objectRepository.deleteByObjectID(objektID);
      objectRepository.save(dataObject);
      return "Revision wurde gespeichert";
    } catch (Exception e){
      return "Revision konnte nicht gespeichert werden";
    }
  }

  /* App implementiert Oberfläche und hat sowieso Usereinstellungen
  // Returns the user settings for the app
  @GetMapping("/api/user/settings")
  public ResponseEntity<User> userSettingsGet(Authentication authentication) {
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
