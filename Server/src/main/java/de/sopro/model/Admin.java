package de.sopro.model;

import jakarta.persistence.Entity;

@Entity

public class Admin extends GeneralUser {
    // Default
    public Admin() {

    }

    /*
    // for comfort, we dont need it
    public Admin(String username, String password) {
        setUsername(username);
        setPassword(password);
    }

     */
}
