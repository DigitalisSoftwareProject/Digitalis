package de.sopro.servicetests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.sopro.model.AttributeType;
import de.sopro.model.DataObject;
import de.sopro.model.ObjectAttribute;
import de.sopro.repository.ObjectRepository;
import de.sopro.service.DataObjectService;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DataObjectServiceTest {

    private ObjectRepository objectRepository;
    private DataObjectService dataObjectService;

    @BeforeEach // runs befor each test
    void setUp() {
        // mock repository
        objectRepository = mock(ObjectRepository.class);
        dataObjectService = new DataObjectService(objectRepository);
    }

    @Test
    void addOrUpdate_createsNewAttribute() {
        // build a source-object with empty list
        DataObject source = new DataObject();
        source.setObjectAttributes(new ArrayList<>());

        // build a target-object
        DataObject target = new DataObject();

        when(objectRepository.findById(111L)).thenReturn(Optional.of(source)); // fake-object source with ID 111
        when(objectRepository.findById(222L)).thenReturn(Optional.of(target));// fake-object target with ID 222

        // use dataObjectService - Method, with source and target
        dataObjectService.addOrUpdateReferenceAttribute(111L, 222L, "referenceAttribute"); // use methode we want to
                                                                                           // test

        // is everything correct?
        assertEquals(1, source.getObjectAttributes().size());
        assertEquals("referenceAttribute", source.getObjectAttributes().get(0).getName()); // 0= first elem. from
                                                                                           // list,then compare name
        assertEquals(222L, source.getObjectAttributes().get(0).getReferenceObjectID());

        verify(objectRepository, times(1)).save(source);// did we really use this metthode just one time, not multiple
    }

    @Test
    // did not find any sourceObjectId
    void addOrUpdate_sourceNotFound() {
        when(objectRepository.findById(111L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> dataObjectService.addOrUpdateReferenceAttribute(111L, 222L, "referenceAttribute"),
                "Source-Objekt existiert nicht");
        verify(objectRepository, never()).save(any()); // nothing should be saved
    }

    @Test
    // did not find any targetObjectId
    void addOrUpdate_targeteNotFound() {

        DataObject source = new DataObject();
        source.setObjectAttributes(new ArrayList<>());
        // Source exists
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));
        // target does not exists
        when(objectRepository.findById(222L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> dataObjectService.addOrUpdateReferenceAttribute(111L, 222L, "referenceAttribute"),
                "Target-Objekt existiert nicht");
        verify(objectRepository, never()).save(any()); // nothing should be saved

    }

    @Test
    void addOrUpdate_updatesAttribute() {
        DataObject source = new DataObject();
        ObjectAttribute existing = new ObjectAttribute();
        existing.setName("referenceAttribute");
        existing.setAttributeType(AttributeType.REFERENCE);
        existing.setReferenceObjectID(333L); // old id

        source.setObjectAttributes(new ArrayList<>());
        source.getObjectAttributes().add(existing);

        DataObject target = new DataObject();

        // source & target exists
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));
        when(objectRepository.findById(222L)).thenReturn(Optional.of(target));

        dataObjectService.addOrUpdateReferenceAttribute(111L, 222L, "referenceAttribute");
        // no new attribute
        assertEquals(1, source.getObjectAttributes().size());
        // attribute ot updated?
        assertEquals(222L, source.getObjectAttributes().get(0).getReferenceObjectID());
        verify(objectRepository).save(source);

    }

    /*
     * TEST 2
     * 
     * @Transactional
     * public DataObject getReferencedObject(Long sourceObjectID, String
     * attributeName) {
     * 
     * // loading Source-Object
     * DataObject source = objectRepository.findById(sourceObjectID)
     * .orElseThrow(() -> new IllegalArgumentException(
     * "Datenobjekt mit ID: " + sourceObjectID + " nicht gefunden."));
     * 
     * // find referenceAttribute and load targetAttribute
     * return source.getObjectAttributes().stream()
     * .filter(a -> a.getAttributeType() == AttributeType.REFERENCE
     * && attributeName.equals(a.getName()))
     * .findFirst()
     * .map(ObjectAttribute::getReferenceObjectID) // get saved ID
     * .flatMap(objectRepository::findById) // load Object
     * .orElse(null); // if not found = NULL
     * }
     */

    @Test
    void getReferenced_sourceNotFound() {

        when(objectRepository.findById(111L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> dataObjectService.getReferencedObject(111L, "referenceAttribute"),
                "Source-Objekt existiert nicht");
        verify(objectRepository, never()).save(any());

    }

    @Test
    void getReferenced_returnTarget() {
        DataObject source = new DataObject();
        ObjectAttribute referenceAttribute = new ObjectAttribute(); // neues reference-attribut, welches wir testen
                                                                    // werden
        // attribute Eigenschaften:
        referenceAttribute.setName("referenceAttribute");
        referenceAttribute.setAttributeType(AttributeType.REFERENCE);
        referenceAttribute.setReferenceObjectID(222L);// verweist auf target, deswegen diese ID

        source.setObjectAttributes(new ArrayList<>());
        source.getObjectAttributes().add(referenceAttribute);
        // build a target-object
        DataObject target = new DataObject();
        target.setObjectID(222L);
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source)); // fake-object source with ID 111
        when(objectRepository.findById(222L)).thenReturn(Optional.of(target));// fake-object target with ID 222

        DataObject result = dataObjectService.getReferencedObject(111L, "referenceAttribute");

        assertNotNull(result, "Es sollte ein referenziertes Objekt gefunden werden");
        assertEquals(222L, result.getObjectID());
        assertSame(target, result);
        verify(objectRepository, never()).save(any()); // nothing should be saved
    }

    @Test
    void getReferenced_attributeNotFound() {
        DataObject source = new DataObject();
        source.setObjectAttributes(new ArrayList<>());
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));
        DataObject result = dataObjectService.getReferencedObject(111L, "nichtexistierendesAttribut");
        assertNull(result, "Wenn das Attribut nicht gefunden wurde, sollte NULL zurückgegeben werden");
        verify(objectRepository, never()).save(any());
    }// nothing should be saved

    @Test
    void getReferenced_targetNotFound() {
        DataObject source = new DataObject();
        ObjectAttribute referenceAttribute = new ObjectAttribute(); // neues reference-attribut, welches wir testen
                                                                    // werden
        // attribute Eigenschaften:
        referenceAttribute.setName("referenceAttribute");
        referenceAttribute.setAttributeType(AttributeType.REFERENCE);
        referenceAttribute.setReferenceObjectID(333L);// ID existiert nicht, also kann target nicht gefunden werden

        source.setObjectAttributes(new ArrayList<>());
        source.getObjectAttributes().add(referenceAttribute);
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source)); // fake-object source with ID 111
        when(objectRepository.findById(222L)).thenReturn(Optional.empty());// fake-object target with ID 333 NOT FOUND!!

        DataObject result = dataObjectService.getReferencedObject(111L, "referenceAttribute");
        assertNull(result, "Wenn das Target-Objekt nicht gefunden wurde, sollte NULL zurückgegeben werden");

    }

    // TEST 3
    /*
     * @Transactional
     * public void removeReferenceAttribute(Long sourceObjectID, String
     * attributeName) {
     * 
     * DataObject source = objectRepository.findById(sourceObjectID)
     * .orElseThrow(() -> new IllegalArgumentException(
     * "Datenobjekt mit ID: " + sourceObjectID + " nicht gefunden."));
     * 
     * // remove Attribute from list
     * source.getObjectAttributes().removeIf(a -> a.getAttributeType() ==
     * AttributeType.REFERENCE
     * && attributeName.equals(a.getName()));
     * 
     * // save
     * objectRepository.save(source);
     * }
     * 
     * 
     * }
     */

    @Test
    void removeReference_removeAttribute() {
        DataObject source = new DataObject();
        ObjectAttribute referenceAttribute = new ObjectAttribute(); // neues reference-attribut, welches wir testen
                                                                    // werden
        // attribute Eigenschaften:
        referenceAttribute.setName("referenceAttribute");
        referenceAttribute.setAttributeType(AttributeType.REFERENCE);
        referenceAttribute.setReferenceObjectID(222L);// ID existiert nicht, also kann target nicht gefunden werden

        source.setObjectAttributes(new ArrayList<>());
        source.getObjectAttributes().add(referenceAttribute);

        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));
        dataObjectService.removeReferenceAttribute(111L, "referenceAttribute");

        assertEquals(0, source.getObjectAttributes().size()); // list should be empty
        verify(objectRepository, times(1)).save(source);// did we really use this metthode just one time, not multiple.
    }

    @Test
    void removeReference_sourceNotFound() {
        when(objectRepository.findById(111L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> dataObjectService.removeReferenceAttribute(111L, "referenceAttribute"),
                "Source-Objekt existiert nicht");
        verify(objectRepository, never()).save(any());

    }

    @Test
    void removeReference_attributeNotFound() {

        DataObject source = new DataObject();
        source.setObjectAttributes(new ArrayList<>());
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));

        dataObjectService.removeReferenceAttribute(111L, "existiertNicht"); // try to remove attribute that does not
                                                                            // exists
        assertEquals(0, source.getObjectAttributes().size()); // list stayed empty, no error
        verify(objectRepository, times(1)).save(source);// did we really use this metthode just one time, not multiple.
    }

    @Test
    void removeReference_removeRightAttribute() {
        DataObject source = new DataObject();
        ObjectAttribute referenceAttribute1 = new ObjectAttribute(); // Attribute No.1
        referenceAttribute1.setName("referenceAttribute1");
        referenceAttribute1.setAttributeType(AttributeType.REFERENCE);
        referenceAttribute1.setReferenceObjectID(222L);
        // zweites attribute
        ObjectAttribute referenceAttribute2 = new ObjectAttribute(); // Attribute No.2
        referenceAttribute2.setName("referenceAttribute2");
        referenceAttribute2.setAttributeType(AttributeType.REFERENCE);
        referenceAttribute2.setReferenceObjectID(333L);

        source.setObjectAttributes(new ArrayList<>());
        source.getObjectAttributes().add(referenceAttribute1); // No.1
        source.getObjectAttributes().add(referenceAttribute2);// No.2
        when(objectRepository.findById(111L)).thenReturn(Optional.of(source));
        dataObjectService.removeReferenceAttribute(111L, "referenceAttribute1");

        assertEquals(1, source.getObjectAttributes().size()); // list has one attribute
        assertEquals("referenceAttribute2", source.getObjectAttributes().get(0).getName());
        verify(objectRepository, times(1)).save(source);

    }
}
