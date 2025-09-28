package de.sopro.service.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

/*
 * so that the XML looks like that:
 * <formDefinition name = "..."><attributes>...<formDefinition>
 * NO intern Id-Attribut
 */

@JacksonXmlRootElement(localName = "formDefinition")
public class FormDefinitionDTO {
    @JacksonXmlProperty(isAttribute = true, localName = "name")
    public String displayName;

    // liste an Attributen
    @JacksonXmlElementWrapper(localName = "attributes")
    @JacksonXmlProperty(localName = "attribute")
    public List<AttributeDTO> attributes = new ArrayList<>();

}
