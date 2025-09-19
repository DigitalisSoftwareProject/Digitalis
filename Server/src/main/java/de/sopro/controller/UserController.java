package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@Controller
public class UserController extends HomeController {

    @GetMapping("/user/home")
    public String userHomepage(Model model){
        return "homepage";
    }

    @GetMapping("/user/meldeformulare")
    public String listForm(Model model){
        return "list";
    }

    @GetMapping("/user/meldeformulare/{name}")
    public String findByName(Model model){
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
}
