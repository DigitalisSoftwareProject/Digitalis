package de.sopro.controller;

import de.sopro.model.*;
import de.sopro.repository.*;
import de.sopro.security.JwtUtil;
import de.sopro.service.RevisionService;
import de.sopro.service.TriggerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier; // ← WICHTIG: Dieses Import fehlt!
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import java.text.SimpleDateFormat;

import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.text.html.Option;

@RestController
public class UserRestController {
    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    @Autowired
    NotificationboxRepository notificationboxRepository;

    @Autowired
    ReporterRepository reporterRepository;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    RevisionService revisionService;

    @Autowired
    TriggerService triggerService;

    private final ObjectMapper objectMapper;

    // Constructor mit @Qualifier für JSON Mapper
    public UserRestController(@Qualifier("jsonMapper") ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private Map<String, Object> buildDataObjectMap(DataObject dataObject) {
        Map<String, Object> map = new HashMap<>();
        for (ObjectAttribute oa : dataObject.getObjectAttributes()) {
            map.put(oa.getName(), oa.getAttributevalue());
        }
        return map;
    }

    @PostMapping(value = "/api/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody LoginRequest request) {
        try {
            System.out.println("Login attempt for username: " + request.getUsername());

            Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());
            System.out.println(optionalUser + "!!!");

            if (optionalUser.isPresent()) {
                User appUser = optionalUser.get();
                System.out.println(appUser + "!!!");

                if (passwordEncoder.matches(request.getPassword(), appUser.getPassword())) {
                    String token = JwtUtil.generateToken(appUser);

                    Map<String, Object> response = Map.of(
                            "token", token,
                            "status", "success",
                            "message", "Login successful",
                            "userId", appUser.getUserId(),
                            "username", appUser.getUsername());

                    System.out.println("Login successful for user: " + appUser.getUsername());
                    return ResponseEntity.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(response);
                }
            }

            Map<String, Object> response = Map.of(
                    "error", "Invalid username or password",
                    "status", "error",
                    "message", "Authentication failed");

            System.out.println("Login failed for username: " + request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            e.printStackTrace();

            Map<String, Object> response = Map.of(
                    "error", "Login failed: " + e.getMessage(),
                    "status", "error",
                    "message", "Internal server error");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        }
    }

    // App user sends register data and gets back a login token, so the app user is
    // instantly logged in
    @PostMapping(value = "/api/registrieren", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody RegisterRequest request) {
        try {
            // Username-Prüfung
            boolean usernameExists = userRepository.findByUsername(request.getUsername()).isPresent()
                    || adminRepository.findByUsername(request.getUsername()).isPresent()
                    || reporterRepository.findByUsername(request.getUsername()).isPresent();

            if (usernameExists) {
                Map<String, Object> errorResponse = Map.of(
                        "error", "Benutzername bereits vergeben",
                        "status", "error");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            }

            // User-Objekt erstellen
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setFirstname(request.getFirstname());
            user.setLastname(request.getLastname());
            user.setAddress(request.getAddress());

            // Birthdate parsen (z.B. "1995-06-15")
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            user.setBirthdate(sdf.parse(request.getBirthdate()));

            User savedUser = userRepository.save(user);
            String token = JwtUtil.generateToken(savedUser);

            Map<String, Object> successResponse = Map.of(
                    "token", token,
                    "status", "success",
                    "userId", savedUser.getUserId(),
                    "username", savedUser.getUsername());

            return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);

        } catch (Exception e) {
            System.err.println("Fehler bei Registrierung: " + e.getMessage());
            e.printStackTrace();

            Map<String, Object> errorResponse = Map.of(
                    "error", "Registrierung fehlgeschlagen: " + e.getMessage(),
                    "status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // API call to get the username
    @GetMapping("/api/user/name")
    public ResponseEntity<String> getUserName(Authentication authentication) throws Exception {
        try {
            String username = authentication.getName();
            String json = objectMapper.writeValueAsString(username);
            return ResponseEntity.ok().header("Content-Type", "application/text").body(json);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Returns object by passing the ID
    @GetMapping("/api/user/objekte/{objektID}")
    public ResponseEntity<String> specificObject(@PathVariable Long objektID) throws Exception {
        try {
            Optional<DataObject> maybeObject = objectRepository.findById(objektID);
            if (maybeObject.isPresent()) {
                DataObject dataObject = maybeObject.get();
                String json = objectMapper.writeValueAsString(dataObject);
                return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Returns all objects of the user
    @GetMapping("/api/user/objekte/eigene")
    public ResponseEntity<String> ownObjects(Authentication authentication) throws Exception {
        String username = authentication.getName();
        Optional<User> maybeUser = userRepository.findByUsername(username);
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();
            Optional<List<DataObject>> maybeObjects = objectRepository.findByUser(user);
            if (maybeObjects.isPresent()) {
                List<DataObject> dataObjectList = maybeObjects.get();
                String json = objectMapper.writeValueAsString(dataObjectList); // Nutze injizierte objectMapper
                return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
            } else {
                return ResponseEntity.noContent().build();
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Returns all released objects
    @GetMapping("/api/user/objekte/oeffentlich")
    public ResponseEntity<String> releasedObjects() throws Exception {
        List<DataObject> dataObjectList = (List<DataObject>) objectRepository.findAll();
        List<DataObject> releasedObjects = new ArrayList<>();
        for (DataObject dataObject : dataObjectList) {
            if (dataObject.getStatus() == Status.RELEASED) {
                releasedObjects.add(dataObject);
            }
        }
        String json = objectMapper.writeValueAsString(releasedObjects); // Nutze injizierte objectMapper
        return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
    }

    // Returns the data of an object to fill a revision for the app
    @GetMapping("/api/user/objekt/{objektID}/revision")
    public ResponseEntity<String> fillRevision(@PathVariable Long objektID) throws Exception {
        Optional<DataObject> maybeObject = objectRepository.findById(objektID);
        if (maybeObject.isPresent()) {
            DataObject dataObject = maybeObject.get();
            String json = objectMapper.writeValueAsString(dataObject); // Nutze injizierte objectMapper
            return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // User send the revision and backend updates his DB
    @PutMapping("/api/user/objekt/revision/{objektID}")
    public ResponseEntity<?> sendRevision(@RequestBody DataObject dataObject, @PathVariable Long objektID) {
        try{
            Optional<DataObject> maybeObject = objectRepository.findById(objektID);
            if (maybeObject.isEmpty()){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            DataObject dataObject1 = maybeObject.get();
            Optional<Form> maybeForm = formRepository.findByDataObject(dataObject1);
            if (maybeForm.isEmpty()){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            Form form = maybeForm.get();
            // Map aus DataObject bauen
            Map<String, Object> dataMap = buildDataObjectMap(dataObject);
            // Trigger prüfen
            boolean triggerActive = triggerService.checkTrigger(form.getFormId(), dataMap);
            if (triggerActive) {
                System.out.println("Mindestens ein Trigger wurde ausgelöst!");
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            revisionService.createRevision(objektID, dataObject);
            return ResponseEntity.ok().build();
        } catch (Exception e){
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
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
        if (maybeForm.isPresent()) {
            Form form = maybeForm.get();
            String json = new ObjectMapper().writeValueAsString(form);
            return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // User sends object and backend saves
    @PostMapping(value = "/api/user/meldeformulare/{name}/{username}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> sendObject(@RequestBody DataObject dataObject, @PathVariable String name,
            @PathVariable String username) {
        try {
            System.out.println("Gesendetes Objekt Status: " + dataObject.getStatus());
            Optional<Form> maybeForm = formRepository.findByName(name);
            if (maybeForm.isPresent()) {
                Form form = maybeForm.get();
                System.out.println("Zugehöriges Formular: " + form.getName());
                dataObject.setForm(form);
                Optional<User> maybeUser = userRepository.findByUsername(username);
                if (maybeUser.isPresent()) {
                    User user = maybeUser.get();
                    System.out.println("Zugehöriger User: " + user.getUsername());
                    dataObject.setUser(user);
                    // Map aus DataObject bauen
                    Map<String, Object> dataMap = buildDataObjectMap(dataObject);
                    // Trigger prüfen
                    boolean triggerActive = triggerService.checkTrigger(form.getFormId(), dataMap);
                    if (triggerActive) {
                        System.out.println("Mindestens ein Trigger wurde ausgelöst!");
                        return ResponseEntity.status(HttpStatus.CONFLICT).build();
                    }
                    objectRepository.save(dataObject);
                    return ResponseEntity.ok().build();
                } else {
                    System.out.println("User konnte nicht gefunden werden");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
                }
            } else {
                System.out.println("Formular konnte nicht gefunden werden");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
        } catch (Exception e) {
            System.out.println("POST ist fehlgeschagen");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

        // Returns the notificationbox of the user for the app
  @GetMapping("/api/user/postfach")
  public ResponseEntity<?> userNotificationBox(Authentication authentication) throws Exception {
      try {
          Optional<User> maybeUser = userRepository.findByUsername(authentication.getName());
          if (maybeUser.isPresent()) {
              User user = maybeUser.get();
              Optional<List<UserNotification>> maybeUserNotificationList = notificationboxRepository.findByGeneralUser(user);
              if (maybeUserNotificationList.isPresent()) {
                  List<UserNotification> userNotificationList = maybeUserNotificationList.get();
                  List<UserNotification> newMessages = new ArrayList<>();
                  for (UserNotification userNotification : userNotificationList) {
                      if (!userNotification.getRead()) {
                          newMessages.add(userNotification);
                          // update message, so it will not appear in the next call
                          userNotification.setRead(true);
                          notificationboxRepository.save(userNotification);
                      }
                  }
                  String json = objectMapper.writeValueAsString(newMessages);
                  return ResponseEntity.ok().header("Content-Type", "application/json").body(json);
              } else {
                  return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
              }
          } else {
              return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
          }
      } catch (Exception e){
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
      }
  }



}