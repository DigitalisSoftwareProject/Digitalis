package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@Controller
public class AdminController extends HomeController{

    @GetMapping("/admin/home")
    public String adminHomepage(Model model){
        return "homepage";
    }

    @GetMapping("/admin/meldeformulare/konfigurieren")
    public String configureForm(Model model){
        return "create-form";
    }

    /*
    @PostMapping("/admin/meldeformulare/new")
    public String releaseForm(Model model){
        return ""
    }
    */

    @GetMapping("/admin/postfach")
    public String adminNotificationBox(Model model){
        return "inbox";
    }

    @GetMapping("/admin/meldeformulare/import")
    public String formImportGet(Model model){
        return "import-form";
    }

    /*
    @PostMapping("/admin/meldeformulare/import")
    public String formImportPost(Model model){

    }
     */

    /*
    @PutMapping("/admin/formular-export/{name}")
    public String formExport(Model model){
        return
    }
     */

    /*
    @PutMapping("/admin/objekt/status-ändern/{objektID}")
    public String changeObjectStatus(Model model){
        return
    }
     */

    /*
    @PutMapping("/admin/objekt/loeschen/{objektID}")
    public String removeObject(Model model){
        return
    }
     */



    @GetMapping("/admin/meldeformulare/struktur/{name}")
    public String showForm(Model model){
        return "overview";
    }

    @GetMapping("/admin/user-anlegen")
    public String createAccountGet(Model model){
        return "create-user";
    }

    /*
    @PostMapping("/admin/user-anlegen")
    public String createAccountPost(Model model){
        return
    }
     */
}
