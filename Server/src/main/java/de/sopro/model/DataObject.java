package de.sopro.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import jakarta.validation.constraints.NotNull;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

// Im Klassendiagramm NUR Object !!!
public class DataObject {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long ObjectID;

    @NotNull
    private Date creationDate;

    @ManyToOne(optional = false) // with this the database is additionally secured
    @JsonIgnore
    @NotNull
    private User user; // Owner of the Object

    @ManyToOne(optional = false)
    @JsonIgnore
    private Form form;

    @OneToMany(mappedBy = "dataObject", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ObjectAttribute> objectAttributes = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Status status;

    public DataObject() {
    }

    // Self-Refernce
    // Predecessor (=Vorgänger), can be null for the first version
    @ManyToOne
    @JsonIgnore
    private DataObject predecessor;

    // successor (=Nachfolger),all direct revisions that reference this object as
    // their predecessor
    @OneToMany(mappedBy = "predecessor")
    private List<DataObject> successors = new ArrayList<>();

    public void setStatus(Status status) {
        this.status = status;
    }

    public Form getForm() {
        return form;
    }

    public Status getStatus() {
        return status;
    }
}
