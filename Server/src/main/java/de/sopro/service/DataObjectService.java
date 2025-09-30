package de.sopro.service;

import org.springframework.stereotype.Service;

import de.sopro.model.DataObject;
import de.sopro.model.ObjectAttribute;
import de.sopro.model.AttributeType;
import de.sopro.repository.ObjectRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import de.sopro.repository.ObjectRepository;

@Service
@RequiredArgsConstructor
public class DataObjectService {
        /*
         * 
         * private final ObjectRepository objectRepository;
         * 
         * /*
         * source Object = current DataObject
         * targetObject = DataObject we want to reference
         * attributeName = Name of the Reference-Attribute
         */

        @Transactional
        public void addOrUpdateReferenceAttribute(Long sourceObjectID, Long targetObjectID, String attributeName) {
                // DataObject we want to attach the reference-ID to.
                DataObject source = objectRepository.findById(sourceObjectID)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Jetziges Datenobjekt mit ID:" + sourceObjectID + " nicht gefunden."));

                // targetObject exists ? Has the reference-ID
                objectRepository.findById(targetObjectID).orElseThrow(() -> new IllegalArgumentException(
                                "Referenzobjekt mit ID:" + targetObjectID + "wurde nicht gefunden."));

                // is there a reference-Attribute with this name in sourceAttribute ?
                ObjectAttribute attribute = source.getObjectAttributes().stream()
                                // find the source Attribute with Type= REFERENCE + this Name
                                .filter(a -> a.getAttributeType() == AttributeType.REFERENCE
                                                && attributeName.equals(a.getName()))
                                .findFirst()// should be just one

                                // if no Attribute found = new Attribute generated
                                .orElseGet(() -> {
                                        ObjectAttribute newAttribute = new ObjectAttribute();
                                        newAttribute.setDataObject(source); // set the Owner (sourceAttribute)
                                        newAttribute.setAttributeType(AttributeType.REFERENCE); // Type = REFERENCE
                                                                                                // (Enum)
                                        newAttribute.setName(attributeName); // new attributeName
                                        source.getObjectAttributes().add(newAttribute); // add new Attribute to List of
                                                                                        // Attribute in sourceAttribute
                                        return newAttribute;
                                });

                attribute.setReferenceObjectID(targetObjectID);// set /update ID
                objectRepository.save(source);// saves sourceObject in DB

        }

        @Transactional
        public DataObject getReferencedObject(Long sourceObjectID, String attributeName) {

                // loading Source-Object
                DataObject source = objectRepository.findById(sourceObjectID)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Datenobjekt mit ID: " + sourceObjectID + " nicht gefunden."));

                // find referenceAttribute and load targetAttribute
                return source.getObjectAttributes().stream()
                                .filter(a -> a.getAttributeType() == AttributeType.REFERENCE
                                                && attributeName.equals(a.getName()))
                                .findFirst()
                                .map(ObjectAttribute::getReferenceObjectID) // get saved ID
                                .flatMap(objectRepository::findById) // load Object
                                .orElse(null); // if not found = NULL
        }

        @Transactional
        public void removeReferenceAttribute(Long sourceObjectID, String attributeName) {

                DataObject source = objectRepository.findById(sourceObjectID)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Datenobjekt mit ID: " + sourceObjectID + " nicht gefunden."));

                // remove Attribute from list
                source.getObjectAttributes().removeIf(a -> a.getAttributeType() == AttributeType.REFERENCE
                                && attributeName.equals(a.getName()));

                // save
                objectRepository.save(source);
        }

}
