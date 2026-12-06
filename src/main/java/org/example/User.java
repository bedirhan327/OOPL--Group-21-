package org.example;

/**
 * Base class for all user roles.
 */
public abstract class User {

    private int id;
    private String username;
    private String name;
    private String surname;

    /**
     * Creates a user with the given information.
     *
     * @param id the user ID
     * @param username the username
     * @param name the user's first name
     * @param surname the user's surname
     */
    public User(int id, String username, String name, String surname) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.surname = surname;
    }

    /**
     * Returns the user ID.
     *
     * @return the user ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the user's first name.
     *
     * @return the first name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the user's surname.
     *
     * @return the surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Updates the user's display name in the current session.
     *
     * @param name new first name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Updates the user's display surname in the current session.
     *
     * @param surname new surname
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }

    /**
     * Returns the role of the user.
     *
     * @return the user role
     */
    public abstract String getRole();
}