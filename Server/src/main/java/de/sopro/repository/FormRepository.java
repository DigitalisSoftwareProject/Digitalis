
package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;
import de.sopro.model.Form;
import java.util.List;
import java.util.Optional;

public interface FormRepository extends CrudRepository<Form, Long> {
    Optional<Form> findByName(String name);
    //Optional<Form> findById(Integer formId);

}
