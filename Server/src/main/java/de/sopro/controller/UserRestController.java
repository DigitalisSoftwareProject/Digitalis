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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE) // Wichtig: JSON als Standard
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

    // Returns the user homepage for the app
    @GetMapping("/api/user/home")
    public ResponseEntity<Map<String, Object>> userHomepage() {
        Map<String, Object> response = Map.of(
            "message", "Welcome to user homepage",
            "status", "success"
        );
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
/* 
    // Returns a list of all forms for the app
    @GetMapping("/api/user/meldeformulare")
    public ResponseEntity<Map<String, Object>> listOfForms() {
        Map<String, Object> response = Map.of(
            "message", "Forms list",
            "status", "success"
        );
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
    

    // User sends object and backend saves it
    @PostMapping(value = "/api/user/meldeformulare/{name}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> sendObject(@RequestBody DataObject dataObject, @PathVariable String name) {
        try {
            objectRepository.save(dataObject);
            Map<String, Object> response = Map.of(
                "message", "Object saved successfully",
                "status", "success"
            );
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = Map.of(
                "error", "Failed to save object: " + e.getMessage(),
                "status", "error"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorResponse);
        }
    }
    */

    // Returns all released objects (proper JSON response)
    @GetMapping("/api/user/objekte/oeffentlich")
    public ResponseEntity<String> releasedObjects() {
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
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }
}