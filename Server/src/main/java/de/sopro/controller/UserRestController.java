package de.sopro.controller;

import de.sopro.model.DataObject;
import de.sopro.model.GeneralUser;
import de.sopro.model.User;
import de.sopro.repository.FormRepository;
import de.sopro.repository.NotificationboxRepository;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import de.sopro.security.JwtUtil;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api") // Basis-Pfad für alle API-Endpunkte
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
  private PasswordEncoder passwordEncoder;

  // Returns the user homepage for the app
  @GetMapping("/user/home")
  public ResponseEntity<Map<String, String>> userHomepage() {
    return ResponseEntity.ok(Map.of("message", "Welcome to user homepage", "status", "success"));
  }

  // User sends his login data to the backend and it returns a JWT token
  @PostMapping("/login")
  public ResponseEntity<?> loginUser(@RequestBody GeneralUser request) {
    try {
      // Suche User in der Datenbank nach Username
      Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

      if (optionalUser.isPresent()) {
        User user = optionalUser.get();

        // Passwort prüfen (BCryptPasswordEncoder)
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {

          // JWT generieren
          String token = JwtUtil.generateToken(user);

          // Token als JSON zurückgeben
          return ResponseEntity.ok(Map.of("token", token, "status", "success"));
        }
      }
      
      // Bei ungültigen Anmeldedaten
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Invalid username or password", "status", "error"));
          
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Login failed: " + e.getMessage(), "status", "error"));
    }
  }
/* 
  // Returns a list of all forms for the app
  @GetMapping("/user/meldeformulare")
  public ResponseEntity<?> listOfForms() {
    try {
      List<?> forms = formRepository.findAll();
      return ResponseEntity.ok(Map.of("forms", forms, "status", "success"));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Failed to fetch forms", "status", "error"));
    }
  }
*/
/* 
  // User sends object and backend saves
  @PostMapping("/user/meldeformulare/{name}")
  public ResponseEntity<?> sendObject(@RequestBody DataObject dataObject, @PathVariable String name) {
    try {
      DataObject savedObject = objectRepository.save(dataObject);
      return ResponseEntity.ok(Map.of("message", "Object saved successfully", "objectId", savedObject.getId(), "status", "success"));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Failed to save object", "status", "error"));
    }
  }

*/

  // Returns all released objects of an specific form for the app
  @GetMapping("/user/objekte/oeffentlich")
  public ResponseEntity<String> releasedObjects() {
    // example json data for app to test
    String json = """
        {
          "status": "success",
          "data": [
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
        }
        """;
    return ResponseEntity.ok(json);
  }

  // Returns the register page for the app
  @GetMapping("/registrieren")
  public ResponseEntity<Map<String, String>> registerMask() {
    return ResponseEntity.ok(Map.of("message", "Register endpoint", "status", "success"));
  }

/* 
  // User registration endpoint
  @PostMapping("/registrieren")
  public ResponseEntity<?> registerUser(@RequestBody User user) {
    try {
      // Check if username already exists
      if (userRepository.findByUsername(user.getUsername()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("error", "Username already exists", "status", "error"));
      }

      // Encrypt password
      String encodedPassword = passwordEncoder.encode(user.getPassword());
      user.setPassword(encodedPassword);

      // Save user
      User savedUser = userRepository.save(user);
      
      return ResponseEntity.ok(Map.of("message", "User registered successfully", "userId", savedUser.getUserId(), "status", "success"));
      
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Registration failed: " + e.getMessage(), "status", "error"));
    }
  }
*/

  // Returns the page to fill a revision for the app
  @GetMapping("/user/objekt/{objektID}/revision")
  public ResponseEntity<?> fillRevision(@PathVariable Long objektID) {
    try {
      Optional<?> object = objectRepository.findById(Math.toIntExact(objektID));
      if (object.isPresent()) {
        return ResponseEntity.ok(Map.of("object", object.get(), "status", "success"));
      } else {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", "Object not found", "status", "error"));
      }
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Failed to fetch object", "status", "error"));
    }
  }
}