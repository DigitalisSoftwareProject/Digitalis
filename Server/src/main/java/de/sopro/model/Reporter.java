package de.sopro.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
//import jakarta.persistence.DiscriminatorValue;

@Entity
@Getter
@Setter
//@DiscriminatorValue("Reporter")
public class Reporter extends GeneralUser {

    @NotNull
    private Integer serviceNr;

    public Reporter() {

    }

    // for comfort, we dont need it
    public Reporter(Long userId, String username, String password, Integer serviceNr) {
        // userId will be generated automatically from GeneralUser. Access after save
        super(username, password); // calls the constructor of th GeneralUser to initialize those fields.
        this.serviceNr = serviceNr;
    }

}
