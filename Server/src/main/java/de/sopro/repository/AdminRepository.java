package de.sopro.repository;

import de.sopro.model.Admin;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Admin;
import java.util.List;

public interface AdminRepository extends CrudRepository<Admin, Long> {
    // List<Admin> findByUsername(String username);
}
