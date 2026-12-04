package org.example;

/**
 * Represents a customer in the application.
 */
public class Customer extends User {

    public Customer(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}