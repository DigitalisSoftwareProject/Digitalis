package de.sopro.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Getter
@Setter

public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer attributeId;

    @NotBlank
    private String name;

    @NotNull
    private Boolean required;

    // An Attribute can only be a STRING,INTEGER, DOUBLE, DATE, REFERENCE
    @NotNull
    @Enumerated(EnumType.STRING)
    private AttributeType attributeType;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Form form;

    @OneToMany(mappedBy = "attribute")
    private List<Trigger> trigger = new ArrayList<>();

    public Attribute() {

    }

}
