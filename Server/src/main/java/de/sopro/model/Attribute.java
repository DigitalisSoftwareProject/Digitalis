package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "attribute")

public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long AttributeId;

    @NotBlank
    @JacksonXmlProperty(localName = "name")
    private String name;

    @NotNull
    @JacksonXmlProperty(localName = "required")
    private Boolean required;

    // An Attribute can only be a STRING,INTEGER, DOUBLE, DATE, REFERENCE
    @NotNull
    @Enumerated(EnumType.STRING)
    @JacksonXmlProperty(isAttribute = true, localName = "attributeType") // can also be changed to a Tag
    private AttributeType attributeType;

    @ManyToOne(optional = false)
    @JsonIgnore
    @JsonBackReference("attribute-form") // to avoid cycle error: @JsonManagedReference in form
    private Form form;


    @OneToMany(mappedBy = "attribute")
    @JsonManagedReference("attribute-trigger")//is a pair with trigger
    private List<Trigger> trigger = new ArrayList<>();

    public Attribute() {

    }

    public void setForm(Form form) {
        this.form = form;
    }

    public @NotBlank String getName() {
        return name;
    }

    public @NotNull AttributeType getAttributeType() {
        return attributeType;
    }

    public @NotNull Boolean getRequired() {
        return required;
    }

    public List<Trigger> getTrigger() {
        return trigger;
    }
}
