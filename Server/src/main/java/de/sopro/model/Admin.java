package de.sopro.model;

import jakarta.persistence.Entity;
//import jakarta.persistence.DiscriminatorValue;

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
