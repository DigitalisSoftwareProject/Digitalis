package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "trigger")

public class Trigger {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long triggerID;

    // An Attribute like age.
    @NotBlank
    @JacksonXmlProperty(localName = "leftCondition")
    private String leftCondition;

    // Operator for the Trigger
    @NotNull
    @JacksonXmlProperty(localName = "conditiontype")
    @Enumerated(EnumType.STRING)
    private Conditiontype conditiontype;

    // Limit
    @NotNull // falls rightCondition eine Zahl ist
    @JacksonXmlProperty(localName = "rightCondition")
    private String rightCondition;

    /* Example = Age GREATER 50 -> leftCondition conditiontype rightCondition */

    // Notification or Rejection can be chosen; is an enum
    @NotNull
    @Enumerated(EnumType.STRING)
    @JacksonXmlProperty(localName = "action")
    private Action action;

    @ManyToOne(optional = false)
    @JsonIgnore
    @JsonBackReference("attribute-trigger") // is a pair with attribute
    @JacksonXmlProperty(localName = "attribute")
    private Attribute attribute;

    public Trigger() {

    }

}
