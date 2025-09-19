package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@Controller
public class UserRestController extends HomeController{


    @GetMapping("/user/home")
    public String userHomepage(Model model){
        return "homepage";
    }

    @GetMapping("/user/meldeformulare")
    public String listOfForms(Model model){
        return "list";
    }

    @GetMapping("/user/meldeformulare/{name}")
    public String findbyName(Model model){
        return "user-form";
    }

    /*
    @PostMapping("/user/meldeformulare/{name}")
    public String sendObject(Model model){
        return
    }
     */

    @GetMapping("/user/postfach")
    public String userNotificationBox(Model model){
        return "inbox";
    }

    @GetMapping("/user/meldeformular/{name}/objekte/eigene")
    public String ownObjects(Model model){
        return "overview";
    }

    @GetMapping("/user/meldeformular/{name}/objekte/öffentlich")
    public String releasedObjects(Model model){
        return "overview";
    }

    @Override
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

    @Override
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

    @GetMapping("/user/objekt/{objektID}/revision")
    public String fillRevision(Model model){
        return "user-form";
    }

    /*
    @PutMapping("/user/objekt/revision/{objektID}")
    public String sendRevision(Model model){
        return
    }
     */

    @GetMapping("/user/settings")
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
