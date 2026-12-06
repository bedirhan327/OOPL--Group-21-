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

    /** Creates the read-only product data access object. */
    public ProductDAO() {
    }

    /**
     * Loads products without allowing changes.
     *
     * @return all product rows ordered by id
     * @throws SQLException when the query fails
     */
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

        /**
         * Creates an immutable product row.
         *
         * @param id product id
         * @param sellerId seller user id
         * @param name product name
         * @param categoryName category name
         * @param price product price
         * @param stockQuantity available stock
         * @param active whether the product is active
         */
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

        /**
         * Gets the product id.
         *
         * @return product id
         */
        public int getId() {
            return id;
        }

        /**
         * Gets the seller user id.
         *
         * @return seller user id
         */
        public int getSellerId() {
            return sellerId;
        }

        /**
         * Gets the product name.
         *
         * @return product name
         */
        public String getName() {
            return name;
        }

        /**
         * Gets the category name.
         *
         * @return category name
         */
        public String getCategoryName() {
            return categoryName;
        }

        /**
         * Gets the product price.
         *
         * @return product price
         */
        public java.math.BigDecimal getPrice() {
            return price;
        }

        /**
         * Gets the available stock.
         *
         * @return available stock
         */
        public int getStockQuantity() {
            return stockQuantity;
        }

        /**
         * Checks whether the product is active.
         *
         * @return active flag
         */
        public boolean isActive() {
            return active;
        }
    }
}
