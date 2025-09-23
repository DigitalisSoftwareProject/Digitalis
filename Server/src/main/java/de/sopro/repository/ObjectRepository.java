
package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;
import java.util.List;
import de.sopro.model.DataObject;
import java.util.Optional;

//DENK DRAN DAS RICHTIGE OBJECT ZU NUTZEN!! MUSS BEIM IMPORT NOCH GEÄNDERT WERDEN
//Geändert LG Kathi ps: will keine fremden Kommentare löschen
public interface ObjectRepository extends CrudRepository<DataObject, Integer> {
    Optional<DataObject> findByUserUserId(Integer userId);


   // List<DataObject> findByForm(String name);
}
