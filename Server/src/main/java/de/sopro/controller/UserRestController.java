package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.FormRepository;
import de.sopro.repository.NotificationboxRepository;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import de.sopro.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.Optional;
import org.springframework.security.core.Authentication;


import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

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

    @Autowired
    PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper;

    public UserRestController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper; // JSON Mapper
    }
    // User sends his login data to the backend and it returns a token
    @PostMapping(value = "/api/login", 
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody LoginRequest request) {
        try {
            System.out.println("Login attempt for username: " + request.getUsername());
            
            Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

            if (optionalUser.isPresent()) {
                User user = optionalUser.get();

                if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                    String token = JwtUtil.generateToken(user);
                    
                    Map<String, Object> response = Map.of(
                        "token", token, 
                        "status", "success",
                        "message", "Login successful",
                        "userId", user.getUserId(),
                        "username", user.getUsername()
                    );
                    
                    System.out.println("Login successful for user: " + user.getUsername());
                    return ResponseEntity.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(response);
                }
            }

            Map<String, Object> errorResponse = Map.of(
                "error", "Invalid username or password", 
                "status", "error",
                "message", "Authentication failed"
            );
            
            System.out.println("Login failed for username: " + request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorResponse);

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = Map.of(
                "error", "Login failed: " + e.getMessage(), 
                "status", "error",
                "message", "Internal server error"
            );
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorResponse);
        }
    }
    

   // Returns a list of all forms for the app
  @GetMapping("/api/user/meldeformulare")
  public ResponseEntity<String> listOfForms() throws Exception {
    List<Form> formList = (List<Form>) formRepository.findAll();
      String json = new ObjectMapper().writeValueAsString(formList);
      return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
  }

  // Returns the page to fill a form for the app
  @GetMapping("/api/user/meldeformulare/{name}")
  public ResponseEntity<String> findbyName(@PathVariable String name) throws Exception {
    Optional<Form> maybeForm = formRepository.findByName(name);
    if (maybeForm.isPresent()){
      Form form = maybeForm.get();
      String json = new ObjectMapper().writeValueAsString(form);
      return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

    // User sends object and backend saves
  @PostMapping("/api/user/meldeformulare/{name}")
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
  public ResponseEntity<String> ownObjects(Authentication authentication) throws Exception {
    String username = authentication.getName();
    Optional<User> maybeUser = userRepository.findByUsername(username);
    if (maybeUser.isPresent()){
      User user = maybeUser.get();
      Optional<List<DataObject>> maybeObjects = objectRepository.findByUser(user);
      if (maybeObjects.isPresent()){
          List<DataObject> dataObjectList = maybeObjects.get();
          String json = new ObjectMapper().writeValueAsString(dataObjectList);
          return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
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
  public ResponseEntity<String> releasedObjects() throws Exception {
    List<DataObject> dataObjectList = (List<DataObject>) objectRepository.findAll();
    List<DataObject> releasedObjects = new ArrayList<>();
    for (DataObject dataObject : dataObjectList){
        if (dataObject.getStatus()==Status.RELEASED){
            releasedObjects.add(dataObject);
        }
    }
    String json = new ObjectMapper().writeValueAsString(releasedObjects);
    return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
    /*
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
     */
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
  public ResponseEntity<String> fillRevision(@PathVariable Long objektID) throws Exception {
    Optional<DataObject> maybeObject = objectRepository.findById(objektID);
    if (maybeObject.isPresent()){
        DataObject dataObject = maybeObject.get();
        String json = new ObjectMapper().writeValueAsString(dataObject);
        return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
    } else {
        return ResponseEntity.notFound().build();
    }
  }

  // User send the revision and backend updates his DB
  @PutMapping("api/user/objekt/revision/{objektID}")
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

   */
}

