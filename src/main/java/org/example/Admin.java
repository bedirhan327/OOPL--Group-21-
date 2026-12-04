package org.example;

/**
 * Represents an administrator in the application.
 */
public class Admin extends Customer {

    public Admin(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}