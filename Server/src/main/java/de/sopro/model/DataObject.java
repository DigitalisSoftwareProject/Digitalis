package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import jakarta.validation.constraints.NotNull;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "dataobject")

// damit es pro rootID nicht mehrere gleiche revisionsnumbern gibt.
@Table(name = "dataObject", uniqueConstraints = {
        @UniqueConstraint(name = "rootIDRevision", columnNames = { "rootID", "revisionNo" }) })

public class DataObject {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long objectID;

    @NotNull
    @JacksonXmlProperty(localName = "creationDate")
    private Date creationDate;

    @ManyToOne(optional = false) // with this the database is additionally secured
    @NotNull
    /*
     * brauchen wir glaub ich nicht
     */
    // @JsonBackReference("DataObject-User")
    @JsonIgnoreProperties({ "dataObjects", "password" })
    @JacksonXmlProperty(localName = "user")
    private User user; // Owner of the Object

    @ManyToOne(optional = false)
    // @JsonBackReference("form-dataObject")
    @JsonIgnoreProperties("dataObject")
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

    // REVISION !!!!!

    @Column(nullable = true)
    private Long rootID;// ID der Revision, wird im service = objectID gesetzt,
    // aber erst nach dem speichern

    @Column(nullable = false) // theoretisch doppelt
    private Integer revisionNo = 0; // Revisionsnummer

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = false; // aktuelle Version, nur 1 darf true sein pro Object

    // DIREKTER Vorgänger
    @ManyToOne
    @JoinColumn(name = "predecessorId")
    private DataObject predecessor;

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

    public void setRootID(Long rootID) {
        this.rootID = rootID;
    }

    public void setRevisionNo(Integer revisionNo) {
        this.revisionNo = revisionNo;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    public Form getForm() {
        return form;
    }

    public Status getStatus() {
        return status;
    }

    public Long getObjectID() {
        return objectID;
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

    public void setObjectAttributes(List<ObjectAttribute> objectAttributes) {
        this.objectAttributes = objectAttributes;
    }

    public Long getRootID() {
        return rootID;
    }

    public Integer getRevisionNo() {
        return revisionNo;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public DataObject getPredecessor() {
        return predecessor;
    }

    public void setPredecessor(DataObject predecessor) {
        this.predecessor = predecessor;
    }

    public void setObjectID(Long objectID) {
        this.objectID = objectID;
    }
}
