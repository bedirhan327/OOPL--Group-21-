package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates and checks seller applications.
 */
public class SellerApplicationDAO {

    /** Creates the seller application data access object. */
    public SellerApplicationDAO() {
    }

    /**
     * One pending seller application.
     */
    public static class PendingApplication {
        private final int applicationId;
        private final int userId;
        private final String storeName;
        private final String reason;

        /**
         * Creates an immutable pending application row.
         *
         * @param applicationId application id
         * @param userId applicant user id
         * @param storeName requested store name
         * @param reason application reason, or null
         */
        public PendingApplication(int applicationId, int userId,
                                  String storeName, String reason) {
            this.applicationId = applicationId;
            this.userId = userId;
            this.storeName = storeName;
            this.reason = reason;
        }

        /**
         * Gets the application id.
         *
         * @return application id
         */
        public int getApplicationId() {
            return applicationId;
        }

        /**
         * Gets the applicant user id.
         *
         * @return applicant user id
         */
        public int getUserId() {
            return userId;
        }

        /**
         * Gets the requested store name.
         *
         * @return store name
         */
        public String getStoreName() {
            return storeName;
        }

        /**
         * Gets the application reason.
         *
         * @return reason, or null
         */
        public String getReason() {
            return reason;
        }
    }

    /**
     * Loads pending applications, oldest first.
     *
     * @return pending applications
     * @throws SQLException when the query fails
     */
    public List<PendingApplication> findPending() throws SQLException {
        String sql = "SELECT application_id, user_id, store_name, reason "
                + "FROM seller_applications "
                + "WHERE status = 'PENDING' "
                + "ORDER BY applied_at";

        List<PendingApplication> applications = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                applications.add(new PendingApplication(
                        rs.getInt("application_id"),
                        rs.getInt("user_id"),
                        rs.getString("store_name"),
                        rs.getString("reason")));
            }
        }

        return applications;
    }

    /**
     * Submits a pending seller application.
     *
     * @param userId     customer id
     * @param storeName  requested store name
     * @param reason     application reason
     * @return true when submitted
     * @throws SQLException on a database failure
     */
    public boolean submit(int userId, String storeName, String reason)
            throws SQLException {

        if (storeName == null || storeName.isBlank()) {
            throw new IllegalArgumentException("Store name cannot be empty.");
        }

        UserDAO userDAO = new UserDAO();
        UserDAO.UserData user = userDAO.findById(userId);

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if ("SELLER".equals(user.getRole())
                || "APPROVED".equals(user.getSellerStatus())) {
            throw new IllegalArgumentException(
                    "You are already an approved seller.");
        }

        if ("PENDING".equals(user.getSellerStatus())
                || hasPendingApplication(userId)) {
            throw new IllegalArgumentException(
                    "You already have a pending seller application.");
        }

        Connection conn = DatabaseConnection.connect();
        try {
            conn.setAutoCommit(false);

            String insertSql = "INSERT INTO seller_applications "
                    + "(user_id, store_name, reason, status) "
                    + "VALUES (?, ?, ?, 'PENDING')";

            try (PreparedStatement insert =
                         conn.prepareStatement(insertSql)) {
                insert.setInt(1, userId);
                insert.setString(2, storeName.trim());

                if (reason == null || reason.isBlank()) {
                    insert.setNull(3, java.sql.Types.VARCHAR);
                } else {
                    insert.setString(3, reason.trim());
                }

                insert.executeUpdate();
            }

            try (PreparedStatement update =
                         conn.prepareStatement(
                                 "UPDATE users SET seller_status = 'PENDING' "
                                         + "WHERE user_id = ?")) {
                update.setInt(1, userId);

                if (update.executeUpdate() != 1) {
                    throw new SQLException("Seller status could not be updated.");
                }
            }

            conn.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    private boolean hasPendingApplication(int userId) throws SQLException {
        String sql = "SELECT 1 FROM seller_applications "
                + "WHERE user_id = ? AND status = 'PENDING'";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
}
