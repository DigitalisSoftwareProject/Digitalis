package de.sopro.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import de.sopro.controller.AdminController;
import de.sopro.controller.AdminController;
import de.sopro.repository.FormRepository;
import de.sopro.service.dto.FormDefinitionDTO;
import de.sopro.service.dto.FormDefinitionDTO;
//import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import de.sopro.service.dto.FormDefinitionDTO;
import de.sopro.service.dto.AttributeDTO;
import de.sopro.model.Attribute;
import de.sopro.service.dto.FormDefinitionDTO;
import de.sopro.service.dto.AttributeDTO;
import de.sopro.model.Attribute;

//Experiment:
import de.sopro.model.Form;

@Service
// @RequiredArgsConstructor
// @RequiredArgsConstructor
@Transactional

public class XMLFormatImpl implements XMLFormat {

    private final AdminController adminController;

    private final AdminController adminController;
    @Autowired
    FormRepository formRepository;

    @Autowired
    XmlMapper xmlMapper;

    XMLFormatImpl(AdminController adminController) {
        this.adminController = adminController;
    } // we get it from @Bean in XmlConfig

    XmlMapper xmlMapper;

    XMLFormatImpl(AdminController adminController) {
        this.adminController = adminController;
    } // we get it from @Bean in XmlConfig

    // EXPORT!!!!!---------------------------
    // EXPORT!!!!!---------------------------
    @Override
    @Transactional(readOnly = true)
    // Form exported from DB
    public String createXML(Long formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new IllegalArgumentException("Form not found: " + formId));

        /*
         * Evtl unnötig da eigtl kein lazyloading implementiert habe
         * Evtl unnötig da eigtl kein lazyloading implementiert habe
         * if (form.getAttributes() != null)
         * form.getAttributes().size(); // PROBLEM GETTER Fehlt
         */

        // Form converted to DTO-Object (just name and all attributes; no Id)
        FormDefinitionDTO dto = new FormDefinitionDTO();
        dto.displayName = form.getName(); // displayName = name of the form

        if (form.getAttributes() != null) { // not empty list of attributes
            /*
             * for every attribute of the list create a DTO-Attribute.
             * There we set the field-name to the name of the entity.
             * The same with type(enum) and required (boolean)
             * 
             */
            for (Attribute a : form.getAttributes()) {
                AttributeDTO attributeDTO = new AttributeDTO();
                attributeDTO.name = a.getName();
                attributeDTO.type = mapEnumToXMLType(a.getAttributeType()); // because we use Enums they need to be
                                                                            // converted to Strings.
                attributeDTO.required = a.getRequired();
                // the new DTO-Attribute get's added to the List of Attributes for this form.
                dto.attributes.add(attributeDTO);
            }
        }
        // DTO-Object converted to XML-String
        // Form converted to DTO-Object (just name and all attributes; no Id)
        FormDefinitionDTO dto = new FormDefinitionDTO();
        dto.displayName = form.getName(); // displayName = name of the form

        if (form.getAttributes() != null) { // not empty list of attributes
            /*
             * for every attribute of the list create a DTO-Attribute.
             * There we set the field-name to the name of the entity.
             * The same with type(enum) and required (boolean)
             * 
             */
            for (Attribute a : form.getAttributes()) {
                AttributeDTO attributeDTO = new AttributeDTO();
                attributeDTO.name = a.getName();
                attributeDTO.type = mapEnumToXMLType(a.getAttributeType()); // because we use Enums they need to be
                                                                            // converted to Strings.
                attributeDTO.required = a.getRequired();
                // the new DTO-Attribute get's added to the List of Attributes for this form.
                dto.attributes.add(attributeDTO);
            }
        }
        // DTO-Object converted to XML-String
        try {
            return xmlMapper.writeValueAsString(form);
        } catch (Exception e) {
            throw new IllegalStateException("XML export failed", e);
        }
    }

    // "help-mapper :) as private method"
    // need it to use type (enum) as dto-object. Changes the enum to a string
    private String mapEnumToXMLType(de.sopro.model.AttributeType type) {
        if (type == null)
            return null; // if there is no enum, XML will show no type-Attribute
        switch (type) { // checks what value the enum type has.
            case STRING:
                return "string";
            case INTEGER:
                return "integer";
            case DOUBLE:
                return "double";
            case DATE:
                return "date";
            case REFERENCE:
                return "reference";
            default:
                return type.name().toLowerCase(); // we dont need it now, but if we have changes :)
        }
    }

    // IMPORT !!!!!----------------

    @Override
    public Form saveForm(String xml) {
        // XML converted to DTO
        // XML converted to DTO
        try {

            // reads the xml(string) and build an object from type FormDefinitionDTO
            FormDefinitionDTO dto = xmlMapper.readValue(xml, FormDefinitionDTO.class);

            // DTO converted to Entity
            Form form = new Form();
            form.setName(dto.displayName);
            form.setDescription("(imported)");// PLACEHOLDER
            ArrayList<Attribute> attribute = new ArrayList<>();

            if (dto.attributes != null) {
                for (AttributeDTO attributeDTO : dto.attributes) {
                    Attribute a = new Attribute();
                    a.setName(attributeDTO.name);
                    a.setRequired(attributeDTO.required != null ? attributeDTO.required : false);
                    a.setAttributeType(mapXMLTypeToEnum(attributeDTO.type));
                    a.setForm(form);
                    a.add(attribute);
                }

            }
            form.setAttributes(attribute);

            // PAUSE es fehlen die beziehung und das speichern mit DTO erneuerung

            form.setAttributes(null);
            // relationships needs to be implemented/restored (bidirectional)
            if (form.getAttributes() != null) {
                form.getAttributes().forEach(a -> a.setForm(form));
            }
            // saves the import-form in DB
            return formRepository.save(form);
        } catch (Exception e) {
            throw new IllegalArgumentException("XML import failed", e);
        }
    }
}
