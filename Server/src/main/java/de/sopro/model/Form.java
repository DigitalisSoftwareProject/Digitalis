package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import de.sopro.model.Form;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "form")
// @JsonIgnoreProperties(ignoreUnknown = true) WÜRDE ich fürs erste lassen,
// erstmal nur valide Formulare akzeptieren.
@JsonIgnoreProperties(ignoreUnknown = true)
public class Form {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id") // attribut is better for id's.
    private Long formId;

    @NotBlank
    @Column(unique = true)
    @JacksonXmlProperty(localName = "name") // tag for content data, more flexible
    private String name;

    @NotBlank
    @JacksonXmlProperty(localName = "description")
    private String description;

    // Returns a List of all triggers that belong to the attributes of this form.
    public List<Trigger> getTriggers() {
        List<Trigger> list = new ArrayList<>();
        for (Attribute a : attributes) {
            if (a.getTrigger() != null) {
                list.addAll(a.getTrigger());
            }
        }
        return list;
    }

    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("attribute-form") // to avoid cycle error: @JsonBackReference in Attribute
    @JacksonXmlElementWrapper(localName = "attributes") // Attribute-List-Wrapper
    @JacksonXmlProperty(localName = "attribute")
    private List<Attribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "form")
    @JacksonXmlElementWrapper(localName = "dataObjects") // DataObject-List-Wrapper
    @JacksonXmlProperty(localName = "dataObjects")
    // @JsonManagedReference("form-dataObject") // to avoid cycle error:
    // @JsonBackReference in DataObject
    @JsonIgnore
    private List<DataObject> dataObject = new ArrayList<>();

    public Form() {

    }

    public @NotBlank String getName() {
        return name;
    }

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    public void setDescription(@NotBlank String description) {
        this.description = description;
    }

    public void setAttributes(List<Attribute> attributes) {
        this.attributes = attributes;
    }

    public List<Attribute> getAttributes() {
        return attributes;
    }

    public Long getFormId() {
        return formId;
    }

    public Form(String description, String name) {
        this.description = description;
        this.name = name;
    }
}
