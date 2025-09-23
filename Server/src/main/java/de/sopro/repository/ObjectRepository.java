package de.sopro.repository;

import de.sopro.model.DataObject;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import de.sopro.model.DataObject;

//DENK DRAN DAS RICHTIGE OBJECT ZU NUTZEN!! MUSS BEIM IMPORT NOCH GEÄNDERT WERDEN
//Geändert LG Kathi ps: will keine fremden Kommentare löschen
public interface ObjectRepository extends CrudRepository<DataObject, Long> {
    // List<DataObject> findByUserId(Long id);
    // List<DataObject> findByForm(String name);
}
