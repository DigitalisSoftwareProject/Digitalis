package de.sopro.servicetests;

import de.sopro.model.DataObject;
import de.sopro.model.Form;
import de.sopro.model.User;
import de.sopro.repository.ObjectRepository;
import de.sopro.repository.UserRepository;
import de.sopro.service.RevisionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RevisionServiceTest {

    private ObjectRepository objectRepository;
    private RevisionService revisionService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        objectRepository = mock(ObjectRepository.class);
        userRepository = mock(UserRepository.class);
        revisionService = new RevisionService();

        try {
            java.lang.reflect.Field objectRepoField = RevisionService.class.getDeclaredField("objectRepository");
            objectRepoField.setAccessible(true);
            objectRepoField.set(revisionService, objectRepository);

            java.lang.reflect.Field userRepoField = RevisionService.class.getDeclaredField("userRepository");
            userRepoField.setAccessible(true);
            userRepoField.set(revisionService, userRepository);
        } catch (Exception e) {
            fail("Konnte Mocks nicht in Service setzen: " + e.getMessage());
        }
    }

    @Test
    void createRevision_newRevision() {
        DataObject currentDataObject = new DataObject();
        currentDataObject.setRevisionNo(0);
        currentDataObject.setIsCurrent(true);

        User testUser = new User();
        Form testForm = new Form();
        currentDataObject.setUser(testUser);
        currentDataObject.setForm(testForm);

        when(objectRepository.findById(111L)).thenReturn(Optional.of(currentDataObject));
        when(objectRepository.save(any(DataObject.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DataObject newDataObject = new DataObject();

        revisionService.createRevision(111L, newDataObject);

        assertFalse(currentDataObject.getIsCurrent(), "Altes DataObjekt darf nicht mehr aktuell sein");
        assertTrue(newDataObject.getIsCurrent(), "Neues DataObjekt soll nun aktuell sein.");
        assertEquals(1, newDataObject.getRevisionNo(), "Revisionsnummer muss hochgezählt werden.");
        assertEquals(currentDataObject, newDataObject.getPredecessor(), "neue Version muss den Vorgänger kennen.");
        assertEquals(111L, newDataObject.getRootID(), "RootID muss übernommen werden.");
        assertEquals(testUser, newDataObject.getUser(), "User muss vom alten Objekt kopiert werden.");
        assertEquals(testForm, newDataObject.getForm(), "Form muss vom alten Objekt kopiert werden.");

        verify(objectRepository, times(1)).save(currentDataObject);
        verify(objectRepository, times(1)).save(newDataObject);

    }

}
