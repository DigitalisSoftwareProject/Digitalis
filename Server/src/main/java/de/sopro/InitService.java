package de.sopro;

import java.text.SimpleDateFormat;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import de.sopro.model.*;
import de.sopro.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;

//sollte theoretisch auch in die Service-datei, außer das ist auch nur eine example klasse

@Service
public class InitService {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserRepository userRepository;

    public void init() throws Exception {

        // Prüfe jeden Benutzer einzeln
        if (!userRepository.existsByUsername("alex")) {
            Date birthdate = new SimpleDateFormat("dd.MM.yyyy").parse("02.12.2004");
            userRepository.save(new User(1L, "alex",
                    passwordEncoder.encode("pw1234"),
                    "Alexander",
                    "Grunwald",
                    birthdate,
                    "Geldbeutel 2"));
            System.out.println("User 'alex' erstellt");
        }

        if (!userRepository.existsByUsername("lisa")) {
            Date birthdate1 = new SimpleDateFormat("dd.MM.yyyy").parse("15.08.1998");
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
            Date birthdate2 = new SimpleDateFormat("dd.MM.yyyy").parse("30.01.1992");
            userRepository.save(new User(3L,
                    "user",
                    passwordEncoder.encode("password"),
                    "Tom",
                    "Schneider",
                    birthdate2,
                    "Bergstraße 7"));
            System.out.println("User 'user' erstellt");
        }
    }
}