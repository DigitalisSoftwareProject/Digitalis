package de.sopro.model;

import java.util.Date;

public class ExampleUser {
    private Long userID;
    private String userName;
    private String firstName;
    private String lastName;
    private String address;
    private Date birthDate;

    public ExampleUser(Long userID, String userName, String firstName, String lastName, String address,
            Date birthDate) {
        this.userID = userID;
        this.userName = userName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.birthDate = birthDate;
    }

    public Long getUserID() {
        return userID;
    }

    public String getUserName() {
        return userName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getAddress() {
        return address;
    }

    public Date getBirthDate() {
        return birthDate;
    }
}
