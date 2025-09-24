package de.sopro.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Admin")
public class Admin extends GeneralUser {
    // Default
    public Admin() {

    }

    // for comfort, we dont need it
    public Admin(String username, String password) {
        // userId will be generated automatically from GeneralUser. Access after save
        super(username, password); // calls the constructor of th GeneralUser to initialize those fields.
    }

}
