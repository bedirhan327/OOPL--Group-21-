package org.example;

import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Handles user authentication.
 */
public class AuthService {

    /**
     * Checks the username and password.
     */
    public User login(String username, String password)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String hash = rs.getString("password_hash");

                    if (BCrypt.checkpw(password, hash)) {

                        int id = rs.getInt("user_id");
                        String name = rs.getString("name");
                        String surname = rs.getString("surname");
                        String role = rs.getString("role");

                        switch (role) {
                            case "CUSTOMER":
                                return new Customer(id, username, name, surname);

                            case "SELLER":
                                return new Seller(id, username, name, surname);

                            case "ADMIN":
                                return new Admin(id, username, name, surname);
                        }
                    }
                }
            }
        }

        return null;
    }
    /**
     * Registers a new customer.
     */
    public void register(String username, String password,
                         String name, String surname, String email)
            throws SQLException {

        if (username.isBlank() || password.isBlank()
                || name.isBlank() || surname.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be empty.");
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password is too long.");
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());

        String sql = "INSERT INTO users " +
                "(username, password_hash, name, surname, email) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, hash);
            stmt.setString(3, name);
            stmt.setString(4, surname);
            stmt.setString(5, email);

            stmt.executeUpdate();
        }
    }
}