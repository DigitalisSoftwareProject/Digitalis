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
import org.springframework.web.bind.annotation.*;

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
    private PasswordEncoder passwordEncoder;

    // Returns the user homepage for the app
    @GetMapping("/api/user/home")
    public String userHomepage() {
        return "homepage";
    }

    // User sends his login data to the backend and it returns a token
    @PostMapping("/api/login")
    public ResponseEntity<?> loginUser(@RequestBody GeneralUser request) {
        try {
            Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

            if (optionalUser.isPresent()) {
                User user = optionalUser.get();

                if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                    String token = JwtUtil.generateToken(user);
                    return ResponseEntity.ok(Map.of("token", token, "status", "success"));
                }
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password", "status", "error"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login failed: " + e.getMessage(), "status", "error"));
        }
    }

    // Returns a list of all forms for the app
    @GetMapping("/api/user/meldeformulare")
    public String listOfForms() {
        return "list";
    }

    // User sends object and backend saves it
    @PostMapping("/user/meldeformulare/{name}")
    public String sendObject(@RequestBody DataObject dataObject, @PathVariable String name) {
        objectRepository.save(dataObject);
        return "homepage";
    }

    // Returns all released objects (example JSON)
    @GetMapping("/api/user/objekte/oeffentlich")
    public String releasedObjects() {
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
    }

    // Returns the login page for the app
    @GetMapping("/api/login")
    public String loginMask() {
        return "login";
    }

    /*
    // Returns the register page for the app
    @GetMapping("/api/registrieren")
    public String registerMask() {
        return "register";
    }

    @PostMapping("/api/registrieren")
    public String registerUser() {
        return "homepage";
    }

    @GetMapping("/api/user/objekt/{objektID}/revision")
    public String fillRevision(@PathVariable Long objektID) {
        // model.addAttribute("object", objectRepository.findById(objektID));
        return "user-form";
    }

    @PutMapping("/user/objekt/revision/{objektID}")
    public String sendRevision(@RequestBody DataObject dataObject, @PathVariable Long objektID) {
        objectRepository.deleteById(objektID);
        objectRepository.save(dataObject);
        return "user-form";
    }

    @GetMapping("/api/user/settings")
    public String userSettingsGet(@RequestBody User user) {
        // model.addAttribute("user", userRepository.findById(user.getUserId()));
        return "settings";
    }

    @PostMapping("/user/settings")
    public String userSettingsPost() {
        return "settings";
    }
    */

}
