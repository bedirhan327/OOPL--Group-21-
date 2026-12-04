package org.example;

/**
 * Represents a seller in the application.
 */
public class Seller extends Customer {

    public Seller(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRole() {
        return "SELLER";
    }
}