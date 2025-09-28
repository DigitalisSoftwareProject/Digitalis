package de.sopro;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import de.sopro.model.*;
import de.sopro.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.swing.text.html.Option;
import javax.xml.crypto.Data;

//sollte theoretisch auch in die Service-datei, außer das ist auch nur eine example klasse

@Service
public class InitService {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    ReporterRepository reporterRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FormRepository formRepository;

    @Autowired
    ObjectRepository objectRepository;

    public void init() throws Exception {

        // Prüfe jeden Benutzer einzeln
        // Initialisiere einen ADMIN und zwei USER accounts
        /*
        Optional<Admin> optionalAdmin = adminRepository.findByUsername("admin");
        if (optionalAdmin.isPresent()){
            Admin admin = optionalAdmin.get();
            adminRepository.delete(admin);
        }

        if (!adminRepository.existsByUsername("admin")) {
            Admin admin = new Admin(
                    "admin",
                    passwordEncoder.encode("password"));

            adminRepository.save(admin);
            System.out.println("Admin  erstellt");
        }
        
        if (!reporterRepository.existsByUsername("reporter")) {
            reporterRepository.save(new Reporter(2L,
                    "reporter",
                    passwordEncoder.encode("password"),
                    1));
            System.out.println("Reporter 'reporter' erstellt");
        }

        if (!userRepository.existsByUsername("user")) {
            java.sql.Date birthdate2 = java.sql.Date.valueOf(LocalDate.of(1992, 1, 30));
            userRepository.save(new User(3L,
                    "user",
                    passwordEncoder.encode("password"),
                    "Tom",
                    "Schneider",
                    birthdate2,
                    "Bergstraße 7"));
            System.out.println("User 'user' erstellt");
        }
        */

        // Initialize Forms
        /*
        Optional<Form> maybeForm = formRepository.findByName("Bikebrennen");
        if (maybeForm.isEmpty()) {
            Form form = new Form();
            form.setName("Bikebrennen");
            form.setDescription("Bikebrennen melden");
            Attribute attribute1 = new Attribute();
            attribute1.setName("Vorname");
            attribute1.setRequired(true);
            attribute1.setAttributeType(AttributeType.STRING);
            attribute1.setForm(form);
            Attribute attribute2 = new Attribute();
            attribute2.setName("Nachname");
            attribute2.setRequired(true);
            attribute2.setAttributeType(AttributeType.STRING);
            attribute2.setForm(form);
            Attribute attribute3 = new Attribute();
            attribute3.setName("Straße");
            attribute3.setRequired(true);
            attribute3.setAttributeType(AttributeType.STRING);
            attribute3.setForm(form);
            Attribute attribute4 = new Attribute();
            attribute4.setName("Hausnummer");
            attribute4.setRequired(true);
            attribute4.setAttributeType(AttributeType.INTEGER);
            attribute4.setForm(form);
            Attribute attribute5 = new Attribute();
            attribute5.setName("PLZ");
            attribute5.setRequired(true);
            attribute5.setAttributeType(AttributeType.INTEGER);
            attribute5.setForm(form);
            Attribute attribute6 = new Attribute();
            attribute6.setName("Ort");
            attribute6.setRequired(true);
            attribute6.setAttributeType(AttributeType.STRING);
            attribute6.setForm(form);
            Attribute attribute7 = new Attribute();
            attribute7.setName("Datum");
            attribute7.setRequired(true);
            attribute7.setAttributeType(AttributeType.DATE);
            attribute7.setForm(form);
            Trigger trigger = new Trigger();
            trigger.setConditiontype(Conditiontype.GREATER);
            trigger.setRightCondition("2025.09.28");
            trigger.setAction(Action.REJECTION);
            trigger.setAttribute(attribute7);
            List<Trigger> triggerList = new ArrayList<>();
            triggerList.add(trigger);
            attribute7.setTrigger(triggerList);
            List<Attribute> attributes = new ArrayList<>();
            attributes.add(attribute1);
            attributes.add(attribute2);
            attributes.add(attribute3);
            attributes.add(attribute4);
            attributes.add(attribute5);
            attributes.add(attribute6);
            attributes.add(attribute7);
            form.setAttributes(attributes);
            formRepository.save(form);
        } else {
            Form form = maybeForm.get();
            formRepository.delete(form);
            /*
            Optional<List<DataObject>> dataObjectList = objectRepository.findByForm(form);
            if (dataObjectList.isPresent()){
                List<DataObject> dataObjectList1 = dataObjectList.get();
                for (DataObject dataObject : dataObjectList1){
                    objectRepository.delete(dataObject);
                }
            }
            formRepository.delete(form);
            */
        //}
        // Initialize Object for Bikebrennen

        /*
        Optional<Form> optionalForm = formRepository.findByName("Bikebrennen");
        if (optionalForm.isPresent()){
            Form bikeForm = optionalForm.get();
            DataObject dataObject = new DataObject();
            dataObject.setForm(bikeForm);
            dataObject.setStatus(Status.OPEN);
            Date date = java.sql.Date.valueOf(LocalDate.of(2025, 1, 1));
            dataObject.setCreationDate(date);
            Optional<User> maybeUser = userRepository.findByUsername("user");
            if (maybeUser.isPresent()) {
                User user = maybeUser.get();
                dataObject.setUser(user);
                objectRepository.save(dataObject);
            }
        }
         */

        // Beispielobjekte für Bikebrennen
        /*
        Optional<User> maybeUser = userRepository.findByUsername("user");
        if (maybeUser.isPresent()) {
            User user = maybeUser.get();
            DataObject dataObject1 = new DataObject();
            dataObject1.setUser(user);
            java.sql.Date date = java.sql.Date.valueOf(LocalDate.of(2025,1,1));
            dataObject1.setCreationDate(date);
            Optional<Form> maybeForm = formRepository.findByName("Bikebrennen");
            if (maybeForm.isPresent()) {
                Form form = maybeForm.get();
                dataObject1.setForm(form);
            }
            ObjectAttribute objectAttribute1 = new ObjectAttribute();
            objectAttribute1.setName("Vorname");
            objectAttribute1.setAttributevalue("Testvorname");
            objectAttribute1.setDataObject(dataObject1);
            objectAttribute1.setAttributeType(AttributeType.STRING);
            ObjectAttribute objectAttribute2 = new ObjectAttribute();
            objectAttribute2.setName("Nachname");
            objectAttribute2.setAttributevalue("Testnachname");
            objectAttribute2.setDataObject(dataObject1);
            objectAttribute2.setAttributeType(AttributeType.STRING);
            ObjectAttribute objectAttribute3 = new ObjectAttribute();
            objectAttribute3.setName("Straße");
            objectAttribute3.setAttributevalue("Teststraße");
            objectAttribute3.setDataObject(dataObject1);
            objectAttribute3.setAttributeType(AttributeType.STRING);
            ObjectAttribute objectAttribute4 = new ObjectAttribute();
            objectAttribute4.setName("Hausnummer");
            objectAttribute4.setAttributevalue("15");
            objectAttribute4.setDataObject(dataObject1);
            objectAttribute4.setAttributeType(AttributeType.INTEGER);
            ObjectAttribute objectAttribute5 = new ObjectAttribute();
            objectAttribute5.setName("PLZ");
            objectAttribute5.setAttributevalue("25335");
            objectAttribute5.setDataObject(dataObject1);
            objectAttribute5.setAttributeType(AttributeType.INTEGER);
            ObjectAttribute objectAttribute6 = new ObjectAttribute();
            objectAttribute6.setName("Ort");
            objectAttribute6.setAttributevalue("Testort");
            objectAttribute6.setDataObject(dataObject1);
            objectAttribute6.setAttributeType(AttributeType.STRING);
            ObjectAttribute objectAttribute7 = new ObjectAttribute();
            objectAttribute7.setName("Datum");
            objectAttribute7.setAttributevalue("2025.01.01");
            objectAttribute7.setDataObject(dataObject1);
            objectAttribute7.setAttributeType(AttributeType.DATE);
            List<ObjectAttribute> objectAttributeList = new ArrayList<>();
            objectAttributeList.add(objectAttribute1);
            objectAttributeList.add(objectAttribute2);
            objectAttributeList.add(objectAttribute3);
            objectAttributeList.add(objectAttribute4);
            objectAttributeList.add(objectAttribute5);
            objectAttributeList.add(objectAttribute6);
            objectAttributeList.add(objectAttribute7);
            dataObject1.setObjectAttributes(objectAttributeList);
            objectRepository.save(dataObject1);
        }

         */
        /*
        Optional<DataObject> maybeObject = objectRepository.findById(16102L);
        if (maybeObject.isPresent()){
            DataObject dataObject = maybeObject.get();
            dataObject.setStatus(Status.RELEASED);
            objectRepository.save(dataObject);
        }
         */
    }
}