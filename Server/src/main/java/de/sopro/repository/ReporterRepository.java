package de.sopro.repository;

import de.sopro.model.Reporter;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import de.sopro.model.Reporter;

public interface ReporterRepository extends CrudRepository<Reporter, Long> {
    // List<Reporter> findByUsername(String username);
}
