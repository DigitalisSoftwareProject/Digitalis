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

    @NotNull
    @JsonIgnore
    private Date creatioDate;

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

}