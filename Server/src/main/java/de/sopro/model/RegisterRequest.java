
package de.sopro.model;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String username;
    private String password;
    private String firstname;
    private String lastname;
    private String address;
    private String birthdate;  // Als String, wird später geparst
    
    // Getter und Setter
}