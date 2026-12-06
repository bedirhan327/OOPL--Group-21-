package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles shopping cart database operations.
 * Each user has one cart, stored as rows of the cart_items table.
 */
public class CartDAO {

    /**
     * Returns the items in the user's cart together with
     * the current price, VAT rate and stock of each product.
     *
     * @param userId id of the user (users.user_id)
     * @return the cart items
     * @throws SQLException when a database operation fails
     */
    public List<CartItem> getCartItems(int userId) throws SQLException {

        List<CartItem> items = new ArrayList<>();

        String sql = "SELECT c.product_id, c.quantity, p.seller_id, " +
                "p.name, p.price, p.vat_rate, p.stock_quantity " +
                "FROM cart_items c " +
                "JOIN products p ON c.product_id = p.product_id " +
                "WHERE c.user_id = ? AND p.is_active = TRUE " +
                "ORDER BY c.added_at";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItem(
                            rs.getInt("product_id"),
                            rs.getInt("seller_id"),
                            rs.getString("name"),
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("vat_rate"),
                            rs.getInt("quantity"),
                            rs.getInt("stock_quantity")));
                }
            }
        }

        return items;
    }

    /**
     * Adds a product to the cart. If the product is already in the cart,
     * the quantity is increased. The total quantity cannot exceed the stock.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @param quantity number of items
     * @throws SQLException when a database operation fails
     */
    public void addToCart(int userId, int productId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        int stock = getActiveStock(productId);

        if (stock < 0) {
            throw new IllegalArgumentException("Product not found.");
        }

        int newQuantity = getQuantityInCart(userId, productId) + quantity;

        if (newQuantity > stock) {
            throw new IllegalArgumentException(
                    "Not enough stock. Available: " + stock);
        }

        String sql = "INSERT INTO cart_items (user_id, product_id, quantity) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            stmt.setInt(3, newQuantity);
            stmt.setInt(4, newQuantity);

            stmt.executeUpdate();
        }
    }

    /**
     * Changes the quantity of a product that is already in the cart.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @param quantity number of items
     * @return true if the product was in the cart
     * @throws SQLException when a database operation fails
     */
    public boolean updateQuantity(int userId, int productId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        int stock = getActiveStock(productId);

        if (quantity > stock) {
            throw new IllegalArgumentException(
                    "Not enough stock. Available: " + Math.max(stock, 0));
        }

        String sql = "UPDATE cart_items SET quantity = ? " +
                "WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setInt(2, userId);
            stmt.setInt(3, productId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Removes a product from the cart.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @return true if the product was in the cart
     * @throws SQLException when a database operation fails
     */
    public boolean removeFromCart(int userId, int productId)
            throws SQLException {

        String sql = "DELETE FROM cart_items " +
                "WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, productId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Removes all products from the cart.
     *
     * @param userId id of the user (users.user_id)
     * @throws SQLException when a database operation fails
     */
    public void clearCart(int userId) throws SQLException {

        String sql = "DELETE FROM cart_items WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Returns the stock of an active product, or -1 if it does not exist.
     *
     * @param productId id of the product (products.product_id)
     * @return the stock, or -1 if the product does not exist
     * @throws SQLException when a database operation fails
     */
    private int getActiveStock(int productId) throws SQLException {

        String sql = "SELECT stock_quantity FROM products " +
                "WHERE product_id = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("stock_quantity") : -1;
            }
        }
    }

    /**
     * Returns how many of a product are already in the cart.
     *
     * @param userId id of the user (users.user_id)
     * @param productId id of the product (products.product_id)
     * @return quantity in the cart, 0 if none
     * @throws SQLException when a database operation fails
     */
    private int getQuantityInCart(int userId, int productId)
            throws SQLException {

        String sql = "SELECT quantity FROM cart_items " +
                "WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("quantity") : 0;
            }
        }
    }
}
