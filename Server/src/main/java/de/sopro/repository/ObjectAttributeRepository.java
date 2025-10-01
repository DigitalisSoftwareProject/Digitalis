package de.sopro.repository;

import de.sopro.model.DataObject;
import de.sopro.model.ObjectAttribute;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ObjectAttributeRepository extends CrudRepository<ObjectAttribute, Long> {
    Optional<ObjectAttribute> findByName(String name);
    List<ObjectAttribute> findByDataObject(DataObject dataObject);
}
