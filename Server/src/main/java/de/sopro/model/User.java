package de.sopro.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;
//import jakarta.persistence.DiscriminatorValue;

//Additional Imports:
import java.util.Date; //for birthdate

@Entity
@Getter
@Setter
//@DiscriminatorValue("User")
public class User extends GeneralUser {

    @NotBlank
    private String firstname;

    @NotBlank
    private String lastname;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthdate;

    @NotBlank
    private String address;

    // relationships: DataObject & UserNotification
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    //@JsonManagedReference("DataObject-User")
    @JsonIgnore
    private List<DataObject> dataObjects = new ArrayList<>(); // the list can not be null.

    @OneToMany(mappedBy = "generalUser", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<UserNotification> userNotifications;

    // Default
    public User() {
    }

    // Hab das Problem glaub ich behoben, weiß aber nicht ob es funktioniert hat, da
    // ich keine Fehlermeldung bekomme :( )
    // for comfort, we dont need it
    public User(Long userID, String username, String password, String firststname, String lastname, Date birthdate,
            String address) {
        // userId will be generated automatically from GeneralUser. Access after save
        super(username, password); // calls the constructor of th GeneralUser to initialize those fields.
        this.firstname = firststname;
        this.lastname = lastname;
        this.birthdate = birthdate;
        this.address = address;

    }

    public @NotBlank String getFirstname() {
        return firstname;
    }

    public @NotBlank String getLastname() {
        return lastname;
    }

    public @NotNull Date getBirthdate() {
        return birthdate;
    }

    public @NotBlank String getAddress() {
        return address;
    }

    public List<DataObject> getDataObjects() {
        return dataObjects;
    }

    public void setFirstname(@NotBlank String firstname) {
        this.firstname = firstname;
    }

    public void setLastname(@NotBlank String lastname) {
        this.lastname = lastname;
    }

    public void setBirthdate(@NotNull Date birthdate) {
        this.birthdate = birthdate;
    }

    public void setAddress(@NotBlank String address) {
        this.address = address;
    }

    public void setDataObjects(List<DataObject> dataObjects) {
        this.dataObjects = dataObjects;
    }

    public List<UserNotification> getUserNotifications() {
        return userNotifications;
    }

    public void setUserNotifications(List<UserNotification> userNotifications) {
        this.userNotifications = userNotifications;
    }
}
