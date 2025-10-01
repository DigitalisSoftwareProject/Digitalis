package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "trigger")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Trigger {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long triggerID;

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

    // An Attribute like age.
    @ManyToOne(optional = false)
    @JsonBackReference("attribute-trigger") // is a pair with attribute
    @JacksonXmlProperty(localName = "attribute")
    private Attribute attribute;

    public void setConditiontype(@NotNull Conditiontype conditiontype) {
        this.conditiontype = conditiontype;
    }

    public void setRightCondition(@NotNull String rightCondition) {
        this.rightCondition = rightCondition;
    }

    public void setAction(@NotNull Action action) {
        this.action = action;
    }

    public void setAttribute(Attribute attribute) {
        this.attribute = attribute;
    }

    public Attribute getAttribute() {
        return attribute;
    }

    public @NotNull Conditiontype getConditiontype() {
        return conditiontype;
    }

    public @NotNull String getRightCondition() {
        return rightCondition;
    }

    public @NotNull Action getAction() {
        return action;
    }
}