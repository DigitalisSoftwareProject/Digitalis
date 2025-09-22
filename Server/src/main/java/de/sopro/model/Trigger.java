package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;

@Entity
@Getter
@Setter

public class Trigger {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long triggerID;

    // An Attribute like age.
    //@OneToOne(optional = false)
    @NotBlank
    private String leftCondition;

    // Operator for the Trigger
    @NotNull
    @Enumerated(EnumType.STRING)
    private Conditiontype conditiontype;

    // Limit
    @NotNull // falls rightCondition eine Zahl ist
    private String rightCondition;

    /* Example = Age GREATER 50 -> leftCondition conditiontype rightCondition */

    // Notification or Rejection can be chosen
    @NotNull
    @Enumerated(EnumType.STRING)
    private Action action;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Attribute attribute;

    public Trigger() {

    }

}
