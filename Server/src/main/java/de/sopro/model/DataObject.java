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
import jakarta.xml.bind.annotation.XmlRootElement;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "dataobject")

// Im Klassendiagramm NUR Object !!!
public class DataObject {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long ObjectID;

    @NotNull
    @JacksonXmlProperty(localName = "creationDate")
    private Date creationDate;

    @ManyToOne(optional = false) // with this the database is additionally secured
    @JsonIgnore
    @NotNull
    /*
     * brauchen wir glaub ich nicht
     * 
     * @JsonBackReference(DataObject-User)
     * 
     * @JacksonXmlProperty(localName = "user")
     */
    private User user; // Owner of the Object

    @ManyToOne(optional = false)
    @JsonIgnore
    @JsonBackReference("form-dataObject")
    @JacksonXmlProperty(localName = "form")
    private Form form;

    @OneToMany(mappedBy = "dataObject", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("objectAttribute-dataObject")
    @JacksonXmlProperty(localName = "objectAttributeList")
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

    public void setForm(Form form) {
        this.form = form;
    }

    public void setUser(@NotNull User user) {
        this.user = user;
    }

    public void setCreationDate(@NotNull Date creationDate) {
        this.creationDate = creationDate;
    }

    public Form getForm() {
        return form;
    }

    public Status getStatus() {
        return status;
    }

    public Long getObjectID() {
        return ObjectID;
    }

    public List<ObjectAttribute> getObjectAttributes() {
        return objectAttributes;
    }

    public @NotNull Date getCreationDate() {
        return creationDate;
    }

    public @NotNull User getUser() {
        return user;
    }
}
