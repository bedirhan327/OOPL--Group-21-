package org.example;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles product ratings.
 * Scale is 1-5. A user can rate a product only once,
 * and only if he/she has purchased it.
 */
public class RatingDAO {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    /**
     * Has the user bought this product in any completed order?
     * JOIN: order_items does not have user_id, so we join orders
     * to find who made the order.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @return true if the user bought the product
     * @throws SQLException when a database operation fails
     */
    public boolean hasPurchased(int userId, int productId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM order_items oi " +
                "JOIN orders o ON o.order_id = oi.order_id " +
                "WHERE o.user_id = ? AND oi.product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Checks if the user has already rated the product.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @return true if the user already rated it
     * @throws SQLException when a database operation fails
     */
    public boolean hasRated(int userId, int productId) throws SQLException {

        String sql = "SELECT 1 FROM ratings WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Products the user bought but has not rated yet (product id -> name).
     * LEFT JOIN ratings: products with no rating row get NULL in r.*,
     * so "r.rating_id IS NULL" keeps only the unrated ones.
     *
     * @param userId id of the user (users.user_id)
     * @return product id to product name
     * @throws SQLException when a database operation fails
     */
    public Map<Integer, String> getUnratedPurchases(int userId)
            throws SQLException {

        Map<Integer, String> products = new LinkedHashMap<>();

        String sql = "SELECT DISTINCT oi.product_id, oi.product_name " +
                "FROM order_items oi " +
                "JOIN orders o ON o.order_id = oi.order_id " +
                "LEFT JOIN ratings r ON r.product_id = oi.product_id " +
                "AND r.user_id = o.user_id " +
                "WHERE o.user_id = ? AND r.rating_id IS NULL " +
                "ORDER BY oi.product_name";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.put(rs.getInt("product_id"),
                            rs.getString("product_name"));
                }
            }
        }

        return products;
    }

    /**
     * Saves the rating and recalculates the product's average rating
     * in one transaction.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @param score rating from 1 to 5
     * @param comment optional comment, may be empty
     * @throws SQLException when a database operation fails
     */
    public void addRating(int userId, int productId, int score, String comment)
            throws SQLException {

        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("Score must be between "
                    + MIN_SCORE + " and " + MAX_SCORE + ".");
        }

        if (!hasPurchased(userId, productId)) {
            throw new IllegalArgumentException(
                    "You can only rate products you have purchased.");
        }

        if (hasRated(userId, productId)) {
            throw new IllegalArgumentException("You have already rated this product.");
        }

        String insert = "INSERT INTO ratings (product_id, user_id, score, comment) " +
                "VALUES (?, ?, ?, ?)";

        // Average = AVG() of all scores of this product, rounded to 2 decimals.
        String updateAverage = "UPDATE products SET " +
                "avg_rating = (SELECT ROUND(AVG(score), 2) FROM ratings " +
                "WHERE product_id = ?), " +
                "rating_count = (SELECT COUNT(*) FROM ratings " +
                "WHERE product_id = ?) " +
                "WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.connect()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ins = conn.prepareStatement(insert);
                 PreparedStatement upd = conn.prepareStatement(updateAverage)) {

                ins.setInt(1, productId);
                ins.setInt(2, userId);
                ins.setInt(3, score);

                if (comment == null || comment.isBlank()) {
                    ins.setNull(4, Types.VARCHAR);
                } else {
                    ins.setString(4, comment);
                }

                ins.executeUpdate();

                upd.setInt(1, productId);
                upd.setInt(2, productId);
                upd.setInt(3, productId);
                upd.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns {average, count} of a product.
     *
     * @param productId id of the product (products.product_id)
     * @return {average, count}
     * @throws SQLException when a database operation fails
     */
    public double[] getProductRating(int productId) throws SQLException {

        String sql = "SELECT avg_rating, rating_count FROM products " +
                "WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new double[]{rs.getDouble("avg_rating"),
                            rs.getInt("rating_count")};
                }
                return new double[]{0, 0};
            }
        }
    }
}
