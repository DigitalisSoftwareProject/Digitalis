
package de.sopro.repository;

import de.sopro.model.Form;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import de.sopro.model.DataObject;
import java.util.Optional;
import de.sopro.model.User;

//DENK DRAN DAS RICHTIGE OBJECT ZU NUTZEN!! MUSS BEIM IMPORT NOCH GEÄNDERT WERDEN
//Geändert LG Kathi ps: will keine fremden Kommentare löschen
public interface ObjectRepository extends CrudRepository<DataObject, Long> {
    Optional<List<DataObject>> findByUser(User user);
    Optional<List<DataObject>> findByForm(Form form);
    //Optional<DataObject> findByObjectID(Long objectID);
    default void deleteByObjectID(Long objectID){
        Optional<DataObject> maybeObject = findById(objectID);
        if (maybeObject.isPresent()) {
            delete(maybeObject.get());  // CrudRepository.delete()
        } else {
            throw new EntityNotFoundException("Kein Objekt mit ID " + objectID);
        }
    };
}
