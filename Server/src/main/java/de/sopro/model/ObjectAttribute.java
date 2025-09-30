package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@JacksonXmlRootElement(localName = "objectAttribute")
public class ObjectAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(isAttribute = true, localName = "id")
    private Long ObjectAttributeId;

    @NotBlank
    @JacksonXmlProperty(localName = "name")
    private String name;

    @NotBlank
    @JacksonXmlProperty(localName = "attributevalue")
    private String attributevalue;

    @ManyToOne
    @NotNull
    @JsonBackReference("objectAttribute-dataObject")
    @JacksonXmlProperty(localName = "dataobject")
    private DataObject dataObject; // Object got the attributes

    @Enumerated(EnumType.STRING)
    @JacksonXmlProperty(localName = "attributetype")
    private AttributeType attributeType;

    // eine Referenz (in Form einer ID) auf ein bereits gespeichertes DataObject
    // (die ID die wir benutzen gehört diesem Object)
<<<<<<< HEAD
    // Attribut rückseite fehlt
    @Column(name = "refernceObjectID")
    @ManyToOne
    @JacksonXmlProperty(localName = "referenceObjectID")
    private Long referenceObjectID;
=======
    //@Column(name = "refernceObjectID")
    //@ManyToOne
    //@JacksonXmlProperty(localName = "referenceObjectID")
    //private Long referenceObjectID;
>>>>>>> 33fe6fefa9ddcbc54956f9b955bf6ce749519b7a

    // Default
    public ObjectAttribute() {

    }

    public @NotBlank String getAttributevalue() {

        return attributevalue;
    }

    //public Long getReferenceObjectID() {
    //    return referenceObjectID;
    //}

    //public void setReferenceObjectID(Long referenceObjectID) {
    //    this.referenceObjectID = referenceObjectID;
    //}

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    public void setAttributevalue(@NotBlank String attributevalue) {
        this.attributevalue = attributevalue;
    }

    public void setDataObject(@NotNull DataObject dataObject) {
        this.dataObject = dataObject;
    }

    public void setAttributeType(AttributeType attributeType) {
        this.attributeType = attributeType;
    }
}
