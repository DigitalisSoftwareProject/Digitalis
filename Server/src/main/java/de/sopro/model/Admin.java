package de.sopro.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
//@DiscriminatorValue("Admin")
public class Admin extends GeneralUser {

    // Default

    public Admin() {
    }

    public Admin(String username, String password) {
        super(username, password);
    }

}
