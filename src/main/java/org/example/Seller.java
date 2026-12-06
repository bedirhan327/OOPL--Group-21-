package org.example;

/**
 * Represents a seller in the application.
 */
public class Seller extends Customer {

    /**
     * Creates a new seller.
     *
     * @param id the seller ID
     * @param username the username
     * @param name the seller's first name
     * @param surname the seller's surname
     */
    public Seller(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    /**
     * Returns the seller role.
     *
     * @return SELLER
     */
    @Override
    public String getRole() {
        return "SELLER";
    }
}