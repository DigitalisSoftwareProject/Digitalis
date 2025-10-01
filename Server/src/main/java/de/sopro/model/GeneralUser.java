package de.sopro.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;

import lombok.Getter;
import lombok.Setter;

//Additional Imports:
import java.io.Serializable; //Allows to temporarily store entities
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size; //specifies the size, (min/max)
import jakarta.persistence.OneToMany;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType; //to define how our entities are mapped in the database
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorColumn;



@Entity
@Getter
@Setter
//@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
//@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
/*
 * All attributes (including those from the subclasses) are stored in one table.
 * Distinction is made using a discriminator column, which additionally
 * specifies the roles
 */

public abstract class GeneralUser implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long userId;

    /*
     * @NotBlank ->For String; Better then NotEmpty,
     * because spaces aren't allowed here either.
     * BUT for Integer/Date/Boolean/User etc. -> @NotNull
     */

    @NotBlank
    @Column(unique = true, nullable = false) // needs to be unique
    private String username;

    @NotBlank
    //@JsonIgnore
    @Size(min = 6) // minimum password length, maximum length has no limit.
    // INFO = https://agile-coding.blogspot.com/2020/11/validation-with-spring.html
    private String password;

    protected GeneralUser() {
    } // Default

    // this constructor is used by subclasses Admin,Reporter,User
    protected GeneralUser(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public Long getUserId() {
        return userId;
    }

    public @NotBlank String getUsername() {
        return username;
    }

    public @NotBlank @Size(min = 6) String getPassword() {
        return password;
    }

    @OneToMany(mappedBy = "generalUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserNotification> UserNotifications = new ArrayList<>();

    public void setUsername(@NotBlank String username) {
        this.username = username;
    }

    public void setPassword(@NotBlank @Size(min = 6) String password) {
        this.password = password;
    }
}
