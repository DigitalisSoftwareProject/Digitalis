package de.sopro.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.*;
import java.util.Optional;
import java.util.Date;



public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByUserId(Long userId);
    // Suche nach Username 
    Optional<User> findByUsername(String username);

    // Suche nach Vorname
    List<User> findByFirstname(String firstname);

    // Suche nach Nachname
    List<User> findByLastname(String lastname);

    // Suche nach Adresse
    List<User> findByAddress(String address);

    //
    List<User> findByBirthdate(Date birthdate);

    boolean existsByUsername(String username);  

    // Suche nach Username UND Password (für Login)
    //Optional<User> findByUsernameAndPassword(String username, String password);
    
}
