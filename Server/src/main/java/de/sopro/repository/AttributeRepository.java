package de.sopro.repository;

import de.sopro.model.Attribute;
import de.sopro.model.Form;
import de.sopro.model.Trigger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttributeRepository extends JpaRepository<Attribute, Long> {
    Optional<Form> findByForm(Form form);
}
