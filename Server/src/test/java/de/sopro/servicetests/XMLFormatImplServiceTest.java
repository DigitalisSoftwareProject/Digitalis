package de.sopro.servicetests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import de.sopro.model.Attribute;
import de.sopro.model.AttributeType;
import de.sopro.model.Form;
import de.sopro.repository.FormRepository;
import de.sopro.service.XMLFormatImpl;
import de.sopro.service.dto.AttributeDTO;
import de.sopro.service.dto.FormDefinitionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

public class XMLFormatImplServiceTest {
    private FormRepository formRepository;
    private XmlMapper xmlMapper;
    private XMLFormatImpl xmlFormat;

    @BeforeEach
    void setUp() {
        formRepository = mock(FormRepository.class);
        xmlMapper = new XmlMapper();
        xmlFormat = new XMLFormatImpl();

        try {
            java.lang.reflect.Field repoField = XMLFormatImpl.class.getDeclaredField("formRepository");
            repoField.setAccessible(true);
            repoField.set(xmlFormat, formRepository);

            java.lang.reflect.Field mapperField = XMLFormatImpl.class.getDeclaredField("xmlMapper");
            mapperField.setAccessible(true);
            mapperField.set(xmlFormat, xmlMapper);
        } catch (Exception e) {
            fail("Konnte Felder nicht setzen: " + e.getMessage());
        }

    }

    @Test
    void createXML_FormToXML() {
        Form form = new Form();
        form.setName("TestForm");
        form.setDescription("Test Beschreibung");

        Attribute attribute = new Attribute();
        attribute.setName("username");
        attribute.setAttributeType(AttributeType.STRING);
        attribute.setRequired(true);

        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(attribute);
        form.setAttributes(attributes);

        when(formRepository.findById(111L)).thenReturn(Optional.of(form));
        String xml = xmlFormat.createXML(111L);

        assertNotNull(xml, "XML sollte nicht NULL sein");
        assertTrue(xml.contains("TestForm"), "XML sollte den Formnamen(TestForm) enthalten");
        assertTrue(xml.contains("username"), "XML sollte den Attributnamen enthalten");
        assertTrue(xml.contains("string"), "XML sollte den Attributtyp (String) enthalten");

        verify(formRepository, times(1)).findById(111L);
        System.out.println("Generated XML:");
        System.out.println(xml);

    }
}
