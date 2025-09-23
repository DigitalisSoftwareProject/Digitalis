package de.sopro.repository;

import de.sopro.model.Form;
import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Form;
import java.util.List;

import java.util.List;

public interface FormRepository extends CrudRepository<Form, Long> {
    // List<Form> findByName(String name);
}
