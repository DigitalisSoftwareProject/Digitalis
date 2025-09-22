package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;
import java.util.List;

//DENK DRAN DAS RICHTIGE OBJECT ZU NUTZEN!! MUSS BEIM IMPORT NOCH GEÄNDERT WERDEN
public interface ObjectRepository extends CrudRepository<Object, Long> {
    List<Object> findByUserId(Long id);
    List<Object> findByForm(String name);
}
