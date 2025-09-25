

package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.Reporter;

import java.util.Optional;

public interface ReporterRepository extends CrudRepository<Reporter, Long> {
    Optional<Reporter> findByUsername(String username);

    
    //Optional<Reporter> findById(Integer userId);
    
    boolean existsByUsername(String username); 
}


