package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class ExampleObjectAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long ObjectAttributeId;

    @NotBlank
    private String name;

    @ManyToOne
    @NotNull
    @JsonIgnore
    private ExampleDataObject exampleDataObject; // Object got the attributes

    @Enumerated(EnumType.STRING)
    private AttributeType attributeType;

    // Default
    public ExampleObjectAttribute() {

    }

}
