package org.example;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles coupon database operations.
 */
public class CouponDAO {

    /**
     * Coupons of the user that are not used and not expired.
     *
     * @param userId id of the user (users.user_id)
     * @return the usable coupons
     * @throws SQLException when a database operation fails
     */
    public List<Coupon> getAvailableCoupons(int userId) throws SQLException {

        List<Coupon> coupons = new ArrayList<>();

        String sql = "SELECT * FROM coupons " +
                "WHERE user_id = ? AND is_used = FALSE " +
                "AND (expires_at IS NULL OR expires_at > NOW()) " +
                "ORDER BY created_at";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    coupons.add(createCoupon(rs));
                }
            }
        }

        return coupons;
    }

    /**
     * Finds a usable coupon of the user by its code.
     * Returns null if the code is wrong, used, expired or belongs to someone else.
     *
     * @param userId id of the user (users.user_id)
     * @param code coupon code
     * @return the coupon, or null if it cannot be used
     * @throws SQLException when a database operation fails
     */
    public Coupon findUsableCoupon(int userId, String code) throws SQLException {

        String sql = "SELECT * FROM coupons " +
                "WHERE user_id = ? AND code = ? AND is_used = FALSE " +
                "AND (expires_at IS NULL OR expires_at > NOW())";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, code);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? createCoupon(rs) : null;
            }
        }
    }

    /**
     * Builds the correct Coupon subclass from a database row.
     *
     * @param rs current row of a query result
     * @return a PercentageCoupon or FixedAmountCoupon
     * @throws SQLException when a database operation fails
     */
    public static Coupon createCoupon(ResultSet rs) throws SQLException {

        int id = rs.getInt("coupon_id");
        String code = rs.getString("code");
        var value = rs.getBigDecimal("discount_value");
        var minTotal = rs.getBigDecimal("min_cart_total");

        Timestamp expires = rs.getTimestamp("expires_at");
        LocalDateTime expiresAt = expires == null ? null : expires.toLocalDateTime();

        return switch (rs.getString("discount_type")) {
            case "PERCENTAGE" -> new PercentageCoupon(id, code, value,
                    minTotal, expiresAt);
            case "FIXED" -> new FixedAmountCoupon(id, code, value,
                    minTotal, expiresAt);
            default -> throw new SQLException("Invalid coupon type.");
        };
    }
}
