package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Loads aggregate system statistics for the admin menu.
 */
public class AdminStatisticsDAO {

    /** Creates the system-statistics data access object. */
    public AdminStatisticsDAO() {
    }

    /**
     * Counts users, products, orders and pending seller applications.
     *
     * @return current system counts
     * @throws SQLException when the query fails
     */
    public Statistics load() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM users) AS user_count, "
                + "(SELECT COUNT(*) FROM products) AS product_count, "
                + "(SELECT COUNT(*) FROM orders) AS order_count, "
                + "(SELECT COUNT(*) FROM seller_applications "
                + "WHERE status = 'PENDING') AS pending_application_count";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {
                throw new SQLException("System statistics could not be loaded.");
            }

            return new Statistics(
                    rs.getLong("user_count"),
                    rs.getLong("product_count"),
                    rs.getLong("order_count"),
                    rs.getLong("pending_application_count"));
        }
    }

    /** Immutable system count values. */
    public static class Statistics {
        private final long userCount;
        private final long productCount;
        private final long orderCount;
        private final long pendingApplicationCount;

        /**
         * Creates an immutable set of system counts.
         *
         * @param userCount number of users
         * @param productCount number of products
         * @param orderCount number of orders
         * @param pendingApplicationCount number of pending seller applications
         */
        public Statistics(long userCount, long productCount, long orderCount,
                          long pendingApplicationCount) {
            this.userCount = userCount;
            this.productCount = productCount;
            this.orderCount = orderCount;
            this.pendingApplicationCount = pendingApplicationCount;
        }

        /**
         * Gets the total number of users.
         *
         * @return total user count
         */
        public long getUserCount() {
            return userCount;
        }

        /**
         * Gets the total number of products.
         *
         * @return total product count
         */
        public long getProductCount() {
            return productCount;
        }

        /**
         * Gets the total number of orders.
         *
         * @return total order count
         */
        public long getOrderCount() {
            return orderCount;
        }

        /**
         * Gets the number of pending applications.
         *
         * @return pending application count
         */
        public long getPendingApplicationCount() {
            return pendingApplicationCount;
        }
    }
}
