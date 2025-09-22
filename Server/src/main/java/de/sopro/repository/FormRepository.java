package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

public interface FormRepository extends CrudRepository<Form, Long> {
    List<Form> findByName(String name);
}
