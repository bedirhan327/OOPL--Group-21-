package org.example;

/**
 * Represents an administrator in the application.
 */
public class Admin extends Customer {

    /**
     * Creates a new administrator.
     *
     * @param id the admin ID
     * @param username the username
     * @param name the admin's first name
     * @param surname the admin's surname
     */
    public Admin(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    /**
     * Returns the admin role.
     *
     * @return ADMIN
     */
    @Override
    public String getRole() {
        return "ADMIN";
    }
}