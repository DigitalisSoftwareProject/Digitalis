package de.sopro.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity

public class Admin extends Reporter {

    // Default
    public Admin() {

    }

}
