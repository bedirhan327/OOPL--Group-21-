package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the connection to the MySQL database.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/cmpe343_ecommerce";

    private static final String USER = "myuser";
    private static final String PASSWORD = "1234";

    /**
     * Connects to the MySQL database.
     *
     * @return database connection
     * @throws SQLException if the connection fails
     */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}