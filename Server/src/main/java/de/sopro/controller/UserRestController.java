package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserRestController {


    @GetMapping("/api/user/home")
    public String userHomepage(Model model){
        return "homepage";
    }

    @GetMapping("/api/user/meldeformulare")
    public String listOfForms(Model model){
        return "list";
    }

    @GetMapping("/api/user/meldeformulare/{name}")
    public String findbyName(Model model){
        return "user-form";
    }

    /*
    @PostMapping("/user/meldeformulare/{name}")
    public String sendObject(Model model){
        return
    }
     */

    @GetMapping("/api/user/postfach")
    public String userNotificationBox(Model model){
        return "inbox";
    }

    @GetMapping("/api/user/meldeformular/{name}/objekte/eigene")
    public String ownObjects(Model model){
        return "overview";
    }

    @GetMapping("/api/user/meldeformular/{name}/objekte/öffentlich")
    public String releasedObjects(Model model){
        return "overview";
    }


    @GetMapping("/api/login")
    public String loginMask(Model model){
        return "login";
    }

    /*
    @Override
    @PostMapping("/api/login")
    public String loginUser(Model model){
        return ""
    }

     */


    @GetMapping("/api/registrieren")
    public String registerMask(Model model){
        return "register";
    }

    /*
    @Override
    @PostMapping("/api/registrieren")
    public String registerUser(Model model){
        return
    }
     */

    @GetMapping("/api/user/objekt/{objektID}/revision")
    public String fillRevision(Model model){
        return "user-form";
    }

    /*
    @PutMapping("/user/objekt/revision/{objektID}")
    public String sendRevision(Model model){
        return
    }
     */

    @GetMapping("/api/user/settings")
    public String userSettingsGet(Model model){
        return "settings";
    }

    /*
    @PostMapping("/user/settings")
    public String userSettingsPost(Model model){
        return
    }
     */

}
