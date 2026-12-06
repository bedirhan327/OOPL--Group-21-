package org.example;

/**
 * Base class for all user roles.
 */
public abstract class User {

    private int id;
    private String username;
    private String name;
    private String surname;

    public User(int id, String username, String name, String surname) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.surname = surname;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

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

    public abstract String getRole();
}