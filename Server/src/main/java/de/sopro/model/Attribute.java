package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "attribute")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long AttributeId;

    @NotBlank
    @JacksonXmlProperty(isAttribute = true, localName = "name")
    private String name;

    // true=manatory field; false=optional
    @NotNull
    @JacksonXmlProperty(isAttribute = true, localName = "required")
    private Boolean required;

    // An Attribute can only be a STRING,INTEGER, DOUBLE, DATE, REFERENCE
    @NotNull
    @Enumerated(EnumType.STRING)
    @JacksonXmlProperty(isAttribute = true, localName = "attributeType") // can also be changed to a Tag
    private AttributeType attributeType;

    @ManyToOne(optional = false)
    @JsonBackReference("attribute-form") // to avoid cycle error: @JsonManagedReference in form
    private Form form;

    @OneToMany(mappedBy = "attribute", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("attribute-trigger") // is a pair with trigger
    private List<Trigger> trigger = new ArrayList<>();

    public Attribute() {

    }

    public @NotBlank String getName() {
        return name;
    }

    public @NotNull Boolean getRequired() {
        return required;
    }

    public @NotNull AttributeType getAttributeType() {
        return attributeType;
    }

    public Form getForm() {
        return form;
    }

    public List<Trigger> getTrigger() {
        return trigger;
    }

    public void setForm(Form form) {
        this.form = form;
    }

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    public void setRequired(@NotNull Boolean required) {
        this.required = required;
    }

    public void setAttributeType(@NotNull AttributeType attributeType) {
        this.attributeType = attributeType;
    }

    public void setTrigger(List<Trigger> trigger) {
        this.trigger = trigger;
    }
}
