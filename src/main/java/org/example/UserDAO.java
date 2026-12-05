package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reads and updates rows in the users table.
 * Login and registration stay in {@link AuthService}.
 */
public class UserDAO {

    /**
     * Columns a profile update is allowed to change.
     * The column name is concatenated into SQL, so it must come from this set.
     */
    private static final Set<String> PROFILE_FIELDS = Set.of(
            "name", "surname", "email", "phone", "address", "password_hash"
    );

    private static final Set<String> ROLES = Set.of(
            "CUSTOMER", "SELLER", "ADMIN"
    );

    private static final Set<String> SELLER_STATUSES = Set.of(
            "NONE", "PENDING", "APPROVED", "REJECTED"
    );

    /**
     * Loads one user by primary key.
     *
     * @param userId users.user_id
     * @return the row, or null when no such user exists
     * @throws SQLException when the query fails
     */
    public UserData findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, name, surname, "
                + "email, phone, address, role, seller_status "
                + "FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Loads every user, ordered by id.
     *
     * @return all users, possibly empty
     * @throws SQLException when the query fails
     */
    public List<UserData> findAll() throws SQLException {
        String sql = "SELECT user_id, username, password_hash, name, surname, "
                + "email, phone, address, role, seller_status "
                + "FROM users ORDER BY user_id";

        List<UserData> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }

        return users;
    }

    /**
     * Updates one profile column for one user.
     * {@code password_hash} must already be a hash, never a plain password.
     * Phone and address may be null. Name, surname, email and password hash may not.
     *
     * @param userId   users.user_id
     * @param field    one of name, surname, email, phone, address, password_hash
     * @param newValue the new column value
     * @throws SQLException              when the update fails
     * @throws IllegalArgumentException  when the field is not allowed, the value is empty, or the user does not exist
     */
    public void updateProfileField(int userId, String field, String newValue)
            throws SQLException {

        if (field == null || !PROFILE_FIELDS.contains(field)) {
            throw new IllegalArgumentException("This field cannot be updated.");
        }

        if (newValue != null && !field.equals("password_hash")) {
            newValue = newValue.trim();
        }

        boolean optional = field.equals("phone") || field.equals("address");

        if (!optional && (newValue == null || newValue.isBlank())) {
            throw new IllegalArgumentException("This field cannot be empty.");
        }

        if (field.equals("email")
                && !newValue.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        String sql = "UPDATE users SET " + field + " = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect()) {

            if (field.equals("email")) {
                requireEmailFree(conn, userId, newValue);
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                if (optional && (newValue == null || newValue.isBlank())) {
                    stmt.setNull(1, java.sql.Types.VARCHAR);
                } else {
                    stmt.setString(1, newValue);
                }

                stmt.setInt(2, userId);
                requireOneRow(stmt.executeUpdate());
            }
        }
    }

    private void requireEmailFree(Connection conn, int userId, String email)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ? AND user_id <> ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException(
                            "This email is already in use.");
                }
            }
        }
    }

    /**
     * Sets users.role. Allowed values are CUSTOMER, SELLER and ADMIN.
     *
     * @param userId users.user_id
     * @param role   the new role
     * @throws SQLException             when the update fails
     * @throws IllegalArgumentException when the role is unknown or the user does not exist
     */
    public void updateRole(int userId, String role) throws SQLException {
        if (role == null || !ROLES.contains(role)) {
            throw new IllegalArgumentException("Unknown role.");
        }

        String sql = "UPDATE users SET role = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            stmt.setInt(2, userId);
            requireOneRow(stmt.executeUpdate());
        }
    }

    /**
     * Sets users.seller_status.
     * Allowed values are NONE, PENDING, APPROVED and REJECTED.
     *
     * @param userId       users.user_id
     * @param sellerStatus the new seller status
     * @throws SQLException             when the update fails
     * @throws IllegalArgumentException when the status is unknown or the user does not exist
     */
    public void updateSellerStatus(int userId, String sellerStatus)
            throws SQLException {

        if (sellerStatus == null || !SELLER_STATUSES.contains(sellerStatus)) {
            throw new IllegalArgumentException("Unknown seller status.");
        }

        String sql = "UPDATE users SET seller_status = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sellerStatus);
            stmt.setInt(2, userId);
            requireOneRow(stmt.executeUpdate());
        }
    }

    private UserData mapRow(ResultSet rs) throws SQLException {
        return new UserData(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("name"),
                rs.getString("surname"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("role"),
                rs.getString("seller_status")
        );
    }

    private void requireOneRow(int updatedRows) {
        if (updatedRows != 1) {
            throw new IllegalArgumentException("User not found.");
        }
    }

    /**
     * One users-table row.
     * Kept separate from {@link User} because that class does not store
     * email, phone, address, seller status or the password hash.
     */
    public static class UserData {

        private final int id;
        private final String username;
        private final String passwordHash;
        private final String name;
        private final String surname;
        private final String email;
        private final String phone;
        private final String address;
        private final String role;
        private final String sellerStatus;

        /**
         * @param id           users.user_id
         * @param username     login name
         * @param passwordHash stored hash, never a plain password
         * @param name         first name
         * @param surname      last name
         * @param email        email address
         * @param phone        phone, or null
         * @param address      address, or null
         * @param role         CUSTOMER, SELLER or ADMIN
         * @param sellerStatus NONE, PENDING, APPROVED or REJECTED
         */
        public UserData(int id, String username, String passwordHash,
                        String name, String surname, String email,
                        String phone, String address,
                        String role, String sellerStatus) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.name = name;
            this.surname = surname;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.role = role;
            this.sellerStatus = sellerStatus;
        }

        /** @return users.user_id */
        public int getId() {
            return id;
        }

        /** @return login name */
        public String getUsername() {
            return username;
        }

        /** @return stored password hash */
        public String getPasswordHash() {
            return passwordHash;
        }

        /** @return first name */
        public String getName() {
            return name;
        }

        /** @return last name */
        public String getSurname() {
            return surname;
        }

        /** @return email address */
        public String getEmail() {
            return email;
        }

        /** @return phone, or null */
        public String getPhone() {
            return phone;
        }

        /** @return address, or null */
        public String getAddress() {
            return address;
        }

        /** @return CUSTOMER, SELLER or ADMIN */
        public String getRole() {
            return role;
        }

        /** @return NONE, PENDING, APPROVED or REJECTED */
        public String getSellerStatus() {
            return sellerStatus;
        }
    }
}
