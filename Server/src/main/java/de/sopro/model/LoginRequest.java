package de.sopro.model; // oder ein separates DTO-Package

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
//Wird derzeit genutzt, um den Login per App zu ermöglichen.
//Man könnte theoretisch auch GenerelUser nehmen, aber damit hat es nicht funktioniert... man könnte in Zukunft noch da was testen
public class LoginRequest {
    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}