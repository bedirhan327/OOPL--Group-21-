package org.example;

import java.sql.*;

/**
 * Shows the purchase history (completed orders) of a user.
 */
public class PurchaseHistory {

    /**
     * Shows the menu.
     *
     * @param userId id of the user (users.user_id)
     */
    public void show(int userId) {

        // LEFT JOIN: orders without a coupon must also be listed.
        // For those orders c.code is NULL.
        String ordersSql = "SELECT o.order_id, o.created_at, o.subtotal, " +
                "o.vat_total, o.discount_amount, o.shipping_fee, " +
                "o.total_amount, o.payment_method, o.status, c.code " +
                "FROM orders o " +
                "LEFT JOIN coupons c ON o.coupon_id = c.coupon_id " +
                "WHERE o.user_id = ? " +
                "ORDER BY o.created_at DESC";

        String itemsSql = "SELECT product_name, quantity, unit_price, " +
                "line_total FROM order_items WHERE order_id = ?";

        System.out.println(ConsoleColors.CYAN +
                "\n=== PURCHASE HISTORY ===" + ConsoleColors.RESET);

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement orders = conn.prepareStatement(ordersSql);
             PreparedStatement items = conn.prepareStatement(itemsSql)) {

            orders.setInt(1, userId);

            try (ResultSet rs = orders.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;
                    int orderId = rs.getInt("order_id");

                    System.out.println("==============================");
                    System.out.println("Order #" + orderId + " - "
                            + rs.getTimestamp("created_at"));
                    System.out.println("Status: " + rs.getString("status")
                            + " | Payment: " + rs.getString("payment_method"));

                    items.setInt(1, orderId);

                    try (ResultSet item = items.executeQuery()) {
                        while (item.next()) {
                            System.out.println("  - " + item.getString("product_name")
                                    + " x" + item.getInt("quantity")
                                    + " (" + item.getBigDecimal("unit_price")
                                    + " TL + VAT) = "
                                    + item.getBigDecimal("line_total") + " TL");
                        }
                    }

                    System.out.println("Subtotal: " + rs.getBigDecimal("subtotal")
                            + " TL | VAT: " + rs.getBigDecimal("vat_total") + " TL");

                    if (rs.getString("code") != null) {
                        System.out.println("Coupon " + rs.getString("code")
                                + ": -" + rs.getBigDecimal("discount_amount") + " TL");
                    }

                    System.out.println("Shipping: " + rs.getBigDecimal("shipping_fee")
                            + " TL");
                    System.out.println(ConsoleColors.BOLD + "Total: "
                            + rs.getBigDecimal("total_amount") + " TL"
                            + ConsoleColors.RESET);
                }

                if (!found) {
                    System.out.println("You have no purchases yet.");
                }
            }

        } catch (SQLException e) {
            System.out.println(ConsoleColors.RED + "Database error: "
                    + e.getMessage() + ConsoleColors.RESET);
        }
    }
}
