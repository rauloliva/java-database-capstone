package com.project.back_end.DTO;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * DTO representing login request data received from the client.
 * Used as a @RequestBody in controller login endpoints; not persisted.
 */
public class Login {

    // Unique identifier of the user attempting to log in:
    // email for Doctor/Patient, username for Admin.
    // Also accepts "email" or "username" keys in the JSON request body.
    @JsonAlias({"email", "username"})
    private String identifier;

    // Password provided by the user
    private String password;

    // No explicit constructor: relies on the default constructor,
    // so Jackson can instantiate it and populate fields via setters.

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
