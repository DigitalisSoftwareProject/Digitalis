package de.sopro.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import jakarta.validation.constraints.NotBlank;

@Entity
@Getter
@Setter

public class Form {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long FormId;

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    /*
     * // Returns a List of all triggers that belong to the attributes of this form.
     * public List<Trigger> getTriggers() {
     * List<Trigger> list = new ArrayList<>();
     * for (Attribute a : attributes) {
     * if (a.getTrigger() != null) {
     * list.addAll(a.getTrigger());
     * }
     * }
     * return list;
     * }
     * 
     * 
     */
    @OneToMany(mappedBy = "form")
    private List<Attribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "form")
    private List<DataObject> dataObject = new ArrayList<>();

    public Form() {

    }

    public @NotBlank String getName() {
        return name;
    }
}
