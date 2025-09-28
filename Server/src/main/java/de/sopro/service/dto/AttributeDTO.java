package de.sopro.service.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class AttributeDTO {
    @JacksonXmlProperty(isAttribute = true, localName = "name")
    public String name;

    @JacksonXmlProperty(isAttribute = true, localName = "type")
    public String type;

    @JacksonXmlProperty(isAttribute = true, localName = "required")
    public Boolean required;
}
