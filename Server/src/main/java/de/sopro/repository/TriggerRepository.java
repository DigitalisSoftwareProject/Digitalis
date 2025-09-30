package de.sopro.repository;

import de.sopro.model.Attribute;
import org.springframework.data.repository.CrudRepository;

import de.sopro.model.Reporter;

import java.util.Optional;
import de.sopro.model.Trigger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TriggerRepository extends JpaRepository<Trigger, Long> {
    // fetch all triggers of all attributes with this FormId
    //List<Trigger> findByAttribute_Form_FormId(Long formId);
    List<Trigger> findByAttribute(Attribute attribute);

}
