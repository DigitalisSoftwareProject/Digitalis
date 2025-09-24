

package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.Reporter;

import java.util.Optional;

public interface ReporterRepository extends CrudRepository<Reporter, Integer> {
    Optional<Reporter> findByUsername(String username);

    
    boolean existsByUsername(String username); 
    
    Optional<Reporter> findById(Integer userId);
}


