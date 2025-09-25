package de.sopro;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import de.sopro.model.*;
import de.sopro.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.swing.text.html.Option;

//sollte theoretisch auch in die Service-datei, außer das ist auch nur eine example klasse

@Service
public class InitService {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    public void init() throws Exception {

        // Prüfe jeden Benutzer einzeln
        // Initialisiere einen ADMIN und zwei USER accounts
        Optional<Admin> optionalAdmin = adminRepository.findByUsername("admin");
        if (optionalAdmin.isPresent()){
            Admin admin = optionalAdmin.get();
            adminRepository.delete(admin);
        }

        if (!adminRepository.existsByUsername("admin")) {
            Admin admin = new Admin(
                    "admin",
                    passwordEncoder.encode("password"));

            adminRepository.save(admin);
            System.out.println("Admin  erstellt");
        }
        /*
        if (!userRepository.existsByUsername("lisa")) {
            Date birthdate1 = (Date) new SimpleDateFormat("dd.MM.yyyy").parse("15.08.1998");
            userRepository.save(new User(2L,
                    "lisa",
                    passwordEncoder.encode("securePW1"),
                    "Lisa",
                    "Müller",
                    birthdate1,
                    "Sonnenweg 10"));
            System.out.println("User 'lisa' erstellt");
        }

        if (!userRepository.existsByUsername("user")) {
            Date birthdate2 = (Date) new SimpleDateFormat("dd.MM.yyyy").parse("30.01.1992");
            userRepository.save(new User(3L,
                    "user",
                    passwordEncoder.encode("password"),
                    "Tom",
                    "Schneider",
                    birthdate2,
                    "Bergstraße 7"));
            System.out.println("User 'user' erstellt");
        }
         */
        // Initialize Forms
        Optional<Form> maybeForm = formRepository.findByName("Bikebrennen");
        if (maybeForm.isEmpty()) {
            System.out.println("Test");
            Form form = new Form();
            form.setName("Bikebrennen");
            form.setDescription("Bikebrennen melden");
            formRepository.save(form);
        }
        // Initialize Object for Bikebrennen

        Optional<Form> optionalForm = formRepository.findByName("Bikebrennen");
        if (optionalForm.isPresent()){
            Form bikeForm = optionalForm.get();
            DataObject dataObject = new DataObject();
            dataObject.setForm(bikeForm);
            dataObject.setStatus(Status.OPEN);
            Date date = java.sql.Date.valueOf(LocalDate.of(2025, 1, 1));
            dataObject.setCreationDate(date);
            Optional<User> maybeUser = userRepository.findByUsername("user");
            if (maybeUser.isPresent()) {
                User user = maybeUser.get();
                dataObject.setUser(user);
                objectRepository.save(dataObject);
            }
        }
    }
}
