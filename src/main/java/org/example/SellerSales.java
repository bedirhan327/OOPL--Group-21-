package org.example;

import java.sql.*;

/**
 * Displays seller sales history and statistics.
 */
public class SellerSales {

    /**
     * Displays the seller's completed sales.
     *
     * @param sellerId the ID of the logged-in seller
     */
    public void showSalesHistory(int sellerId) {

        String sql = "SELECT oi.order_id, oi.product_name, " +
                "oi.quantity, oi.unit_price, oi.line_total, " +
                "o.created_at " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "WHERE oi.seller_id = ? " +
                "AND o.status = 'DELIVERED' " +
                "ORDER BY o.created_at DESC";

        System.out.println(ConsoleColors.CYAN +
                "\n=== SALES HISTORY ===" + ConsoleColors.RESET);

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);

            try (ResultSet rs = stmt.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("------------------------------");
                    System.out.println("Order ID: " +
                            rs.getInt("order_id"));
                    System.out.println("Product: " +
                            rs.getString("product_name"));
                    System.out.println("Quantity: " +
                            rs.getInt("quantity"));
                    System.out.println("Unit price: " +
                            rs.getBigDecimal("unit_price") + " TL");
                    System.out.println("Total with VAT: " +
                            rs.getBigDecimal("line_total") + " TL");
                    System.out.println("Date: " +
                            rs.getTimestamp("created_at"));
                }

                if (!found) {
                    System.out.println("No sales found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    /**
     * Displays total orders, sold products and sales revenue.
     *
     * @param sellerId the ID of the logged-in seller
     */
    public void showStatistics(int sellerId) {

        String sql = "SELECT COUNT(DISTINCT oi.order_id) AS total_orders, " +
                "COALESCE(SUM(oi.quantity), 0) AS total_sold, " +
                "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS net_sales, " +
                "COALESCE(SUM(oi.line_total), 0) AS total_sales " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "WHERE oi.seller_id = ? " +
                "AND o.status = 'DELIVERED'";

        System.out.println(ConsoleColors.CYAN +
                "\n=== SELLER STATISTICS ===" + ConsoleColors.RESET);

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    System.out.println("Total orders: " +
                            rs.getInt("total_orders"));

                    System.out.println("Products sold: " +
                            rs.getInt("total_sold"));

                    System.out.println("Sales without VAT: " +
                            rs.getBigDecimal("net_sales") + " TL");

                    System.out.println("Sales with VAT: " +
                            rs.getBigDecimal("total_sales") + " TL");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}