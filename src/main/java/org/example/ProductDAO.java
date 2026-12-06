package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides read-only product access for admin and future product modules.
 */
public class ProductDAO {

    /** Loads products without allowing changes. */
    public List<ProductData> findAll() throws SQLException {
        String sql = "SELECT p.product_id, p.seller_id, p.name, p.price, "
                + "p.stock_quantity, p.is_active, c.name AS category_name "
                + "FROM products p "
                + "JOIN categories c ON c.category_id = p.category_id "
                + "ORDER BY p.product_id";

        List<ProductData> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(new ProductData(
                        rs.getInt("product_id"),
                        rs.getInt("seller_id"),
                        rs.getString("name"),
                        rs.getString("category_name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock_quantity"),
                        rs.getBoolean("is_active")));
            }
        }

        return products;
    }

    /** One read-only product row. */
    public static class ProductData {
        private final int id;
        private final int sellerId;
        private final String name;
        private final String categoryName;
        private final java.math.BigDecimal price;
        private final int stockQuantity;
        private final boolean active;

        public ProductData(int id, int sellerId, String name,
                           String categoryName,
                           java.math.BigDecimal price,
                           int stockQuantity, boolean active) {
            this.id = id;
            this.sellerId = sellerId;
            this.name = name;
            this.categoryName = categoryName;
            this.price = price;
            this.stockQuantity = stockQuantity;
            this.active = active;
        }

        public int getId() {
            return id;
        }

        public int getSellerId() {
            return sellerId;
        }

        public String getName() {
            return name;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public java.math.BigDecimal getPrice() {
            return price;
        }

        public int getStockQuantity() {
            return stockQuantity;
        }

        public boolean isActive() {
            return active;
        }
    }
}
