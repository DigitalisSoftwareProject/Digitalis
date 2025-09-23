package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Admin;
import java.util.List;
import java.util.Optional;

public interface AdminRepository extends CrudRepository<Admin, Integer> {
    Optional<Admin> findByUsername(String username);

    
    boolean existsByUsername(String username); 
}

