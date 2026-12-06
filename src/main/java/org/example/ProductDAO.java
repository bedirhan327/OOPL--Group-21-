package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles product database operations.
 */
public class ProductDAO {

    /**
     * Returns all active products sorted by name.
     *
     * @return the list of active products
     * @throws SQLException if a database operation fails
     */
    public List<Product> getAllProducts() throws SQLException {
        return searchProducts("", "name", true);
    }

    /**
     * Searches products by name and sorts the results.
     *
     * @param keyword the text to search for
     * @param sortBy the field used for sorting
     * @param ascending true for ascending order
     * @return the matching products
     * @throws SQLException if a database operation fails
     */
    public List<Product> searchProducts(String keyword,
                                        String sortBy,
                                        boolean ascending)
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String column = switch (sortBy) {
            case "price" -> "price";
            case "rating" -> "avg_rating";
            case "name" -> "name";
            case "stock" -> "stock_quantity";
            default -> "name";
        };

        String direction = ascending ? "ASC" : "DESC";

        String sql = "SELECT * FROM products " +
                "WHERE is_active = TRUE AND name LIKE ? " +
                "ORDER BY " + column + " " + direction;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(createProduct(rs));
                }
            }
        }

        return products;
    }

    /**
     * Creates a product object from a database row.
     *
     * @param rs the current database row
     * @return the created product
     * @throws SQLException if the row cannot be read or the category is invalid
     */
    private Product createProduct(ResultSet rs)
            throws SQLException {

        int id = rs.getInt("product_id");
        int sellerId = rs.getInt("seller_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        var price = rs.getBigDecimal("price");
        var vatRate = rs.getBigDecimal("vat_rate");
        int stock = rs.getInt("stock_quantity");
        double rating = rs.getDouble("avg_rating");

        ProductCondition condition = ProductCondition.valueOf(
                rs.getString("item_condition"));

        return switch (rs.getInt("category_id")) {
            case 1 -> new HomeFurniture(id, sellerId, name,
                    description, price, vatRate,
                    condition, stock, rating);

            case 2 -> new StationeryOffice(id, sellerId, name,
                    description, price, vatRate,
                    condition, stock, rating);

            case 3 -> new Electronics(id, sellerId, name,
                    description, price, vatRate,
                    condition, stock, rating);

            default -> throw new SQLException("Invalid category.");
        };
    }

    /**
     * Adds a new product for a seller.
     *
     * @param product the product to add
     * @param sellerId the seller ID
     * @return true if the product was added
     * @throws SQLException if a database operation fails
     */
    public boolean addProduct(Product product, int sellerId)
            throws SQLException {

        String sql = "INSERT INTO products " +
                "(seller_id, category_id, name, description, " +
                "price, vat_rate, item_condition, stock_quantity) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);
            stmt.setInt(2, getCategoryId(product.getCategory()));
            stmt.setString(3, product.getName());
            stmt.setString(4, product.getDescription());
            stmt.setBigDecimal(5, product.getPrice());
            stmt.setBigDecimal(6, product.getVatRate());
            stmt.setString(7, product.getCondition().name());
            stmt.setInt(8, product.getStockQuantity());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates a product owned by the seller.
     *
     * @param product the product with updated information
     * @param sellerId the seller ID
     * @return true if a row was affected
     * @throws SQLException if a database operation fails
     */
    public boolean updateProduct(Product product, int sellerId)
            throws SQLException {

        String sql = "UPDATE products SET name = ?, " +
                "description = ?, price = ?, vat_rate = ?, " +
                "item_condition = ?, stock_quantity = ? " +
                "WHERE product_id = ? AND seller_id = ? " +
                "AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setBigDecimal(4, product.getVatRate());
            stmt.setString(5, product.getCondition().name());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setInt(7, product.getProductId());
            stmt.setInt(8, sellerId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Marks a seller's product as inactive.
     *
     * @param productId the product ID
     * @param sellerId the seller ID
     * @return true if the product was deactivated
     * @throws SQLException if a database operation fails
     */
    public boolean deleteProduct(int productId, int sellerId)
            throws SQLException {

        String sql = "UPDATE products SET is_active = FALSE " +
                "WHERE product_id = ? AND seller_id = ? " +
                "AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setInt(2, sellerId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Returns the active products of a seller.
     *
     * @param sellerId the seller ID
     * @return the seller's active products
     * @throws SQLException if a database operation fails
     */
    public List<Product> getSellerProducts(int sellerId)
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                "WHERE seller_id = ? AND is_active = TRUE " +
                "ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(createProduct(rs));
                }
            }
        }

        return products;
    }

    /**
     * Returns the database ID of a product category.
     *
     * @param category the product category
     * @return the category ID
     */
    private int getCategoryId(Category category) {
        return switch (category) {
            case HOME_FURNITURE -> 1;
            case STATIONERY_OFFICE -> 2;
            case ELECTRONICS -> 3;
        };
    }
}