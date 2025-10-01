package de.sopro.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.sopro.model.Form;
import de.sopro.model.User;
import de.sopro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import de.sopro.model.DataObject;
import de.sopro.model.ObjectAttribute;
import de.sopro.repository.ObjectRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import javax.swing.text.html.Option;
import java.sql.Date;

@Service
public class RevisionService {

    // new Dataobject with correct revisionsystem, makes new revision and get the
    // history
    @Autowired
    private ObjectRepository objectRepository;

    @Autowired
    private UserRepository userRepository;

    // save the DataObject for the very first time
    @Transactional
    public DataObject newDataObject(DataObject dataObject) {
        dataObject.setRevisionNo(0);
        dataObject.setIsCurrent(true);
        dataObject.setPredecessor(null);

        DataObject savedDataObject = objectRepository.save(dataObject);
        // set rootId = objectId because it's the original
        savedDataObject.setRootID(savedDataObject.getObjectID());
        return objectRepository.save(savedDataObject);// to save rootId
    }

    // create a Revision
    @Transactional
    public void createRevision(Long rootID, DataObject newDataObject) {
        // find the current version of DataObject
        /* Logik passt nicht: rootID ist bei einzelnen Objekten sowieso null
        Optional<DataObject> maybeCurrentObject = objectRepository.findByRootIDAndIsCurrentTrue(rootID);

        if (maybeCurrentObject.isEmpty()) {
            throw new EntityNotFoundException("Keine aktuelle Version mit dieser rootId :" + rootID + " gefunden.");
        }
         */
        // Stattdessen nach ObjektID suchen
        Optional<DataObject> maybeCurrentObject = objectRepository.findById(rootID);
        if (maybeCurrentObject.isEmpty()){
            throw new EntityNotFoundException("Keine aktuelle Version mit dieser ID :" + rootID + " gefunden.");
        }
        DataObject currentObject = maybeCurrentObject.get();
        System.out.println("Current Object ist: " + currentObject.getObjectID());
        // old Version is no longer up to date
        currentObject.setIsCurrent(false);
        objectRepository.save(currentObject);

        //newDataObject.setObjectID(null); // should not have ObjectId
        newDataObject.setRootID(rootID); // same rootId as the original
        newDataObject.setRevisionNo(currentObject.getRevisionNo() + 1); // RevisionNo is increased
        newDataObject.setIsCurrent(true); // this is now the current version
        newDataObject.setPredecessor(currentObject); // link to old version
        newDataObject.setCreationDate(new Date(System.currentTimeMillis())); // current date
        User user = currentObject.getUser();
        newDataObject.setUser(user);
        Form form = currentObject.getForm();
        newDataObject.setForm(form);
        // saves new revision
        System.out.println("Ist zu ende gelaufen vor dem Safe");
        objectRepository.save(newDataObject);
    }

    // copy the attribute from old DataObject to new/current DataObject, so that not
    // every attribute needs to be added.
    // you can just change attributes that needed to be changed
    public void copyAttributes(DataObject source, DataObject target) { // oldVersion, newVersion
        List<ObjectAttribute> copiedAttributes = new ArrayList<>();
        for (ObjectAttribute sourceAttribute : source.getObjectAttributes()) {
            // new instance
            ObjectAttribute newAttribute = new ObjectAttribute();
            newAttribute.setName(sourceAttribute.getName()); // copy name
            newAttribute.setAttributevalue(sourceAttribute.getAttributevalue()); // copy attributevalue
            newAttribute.setAttributeType(sourceAttribute.getAttributeType()); // copy attributeType
            newAttribute.setReferenceObjectID(sourceAttribute.getReferenceObjectID()); // copy referenceObjectID
            newAttribute.setDataObject(target); // link to new DataObject

            copiedAttributes.add(newAttribute);
        }
        // set Attributes that we copied to target-dataobject
        target.setObjectAttributes(copiedAttributes);
    }

    // get new Version of the DataObject
    public Optional<DataObject> getCurrentVersion(Long rootID) {
        return objectRepository.findByRootIDAndIsCurrentTrue(rootID);
    }

    // get all versions of the DataObject, sorted by date with newest first
    public List<DataObject> getAllVersions(Long rootID) {
        return objectRepository.findByRootIDOrderByRevisionNoDesc(rootID);
    }

    // for Admins: get the whole Revision-History (newest to oldest)
    public List<DataObject> getRevisionChain(DataObject currentObject) {
        List<DataObject> chain = new ArrayList<>();
        DataObject current = currentObject;

        // Gehe die predecessor-Kette rückwärts durch
        while (current != null) {
            chain.add(current);
            current = current.getPredecessor();
        }

        return chain;
    }
}
