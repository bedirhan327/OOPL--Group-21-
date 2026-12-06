package org.example;

/**
 * Represents a customer in the application.
 */
public class Customer extends User {

    /**
     * Creates a new customer.
     *
     * @param id the customer ID
     * @param username the username
     * @param name the customer's first name
     * @param surname the customer's surname
     */
    public Customer(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    /**
     * Returns the customer role.
     *
     * @return CUSTOMER
     */
    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}