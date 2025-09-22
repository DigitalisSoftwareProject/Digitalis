package de.sopro.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Reporter extends GeneralUser {

    @NotNull
    private Integer serviceNr;

    public Reporter() {

    }

    /*
    // for comfort, we dont need it
    public Reporter(String username, String password, Integer serviceNr) {
        setUsername(username);
        setPassword(password);
        this.serviceNr = serviceNr;
    }


     */
}
