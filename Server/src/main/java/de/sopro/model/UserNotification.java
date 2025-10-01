package de.sopro.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

//Additional Imports:

import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.ManyToOne;

import java.util.Date;

@Entity
@Getter
@Setter

public class UserNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long UserNotificationId;

    @NotBlank
    private String content;

    /* Brauchen wir nicht
    @NotNull
    @JsonIgnore
    private Date creatioDate;
     */

    @NotNull
    private Boolean read = false;

    @ManyToOne(optional = false)
    @JsonIgnore
    private GeneralUser generalUser;

    @ManyToOne(optional = false)
    @JsonIgnore
    private DataObject dataObject;
 // Default
    public UserNotification() {

    }

    public @NotBlank String getContent() {
        return content;
    }

    public void setContent(@NotBlank String content) {
        this.content = content;
    }

    public @NotNull Boolean getRead() {
        return read;
    }

    public void setRead(@NotNull Boolean read) {
        this.read = read;
    }

    public GeneralUser getGeneralUser() {
        return generalUser;
    }

    public void setGeneralUser(GeneralUser generalUser) {
        this.generalUser = generalUser;
    }

    public DataObject getDataObject() {
        return dataObject;
    }

    public void setDataObject(DataObject dataObject) {
        this.dataObject = dataObject;
    }
}