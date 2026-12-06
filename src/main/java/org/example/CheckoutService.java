package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Completes a purchase. Payment method is only Cash on Delivery (COD)
 * and there is no courier, so a completed order is DELIVERED.
 *
 * Everything is done in ONE transaction: if any step fails,
 * rollback() undoes all of the steps (no half-finished orders).
 */
public class CheckoutService {

    /**
     * Completes the purchase of everything in the user's cart.
     *
     * @param userId id of the user (users.user_id)
     * @param coupon coupon to use, or null for a purchase without a coupon
     * @return the id of the new order
     * @throws SQLException when a database operation fails
     * @throws CheckoutException when the purchase cannot be completed (empty cart, no stock, bad coupon)
     */
    public int checkout(int userId, Coupon coupon)
            throws SQLException, CheckoutException {

        try (Connection conn = DatabaseConnection.connect()) {

            conn.setAutoCommit(false);

            try {
                // 1) Read the cart and lock the product rows (FOR UPDATE),
                //    so nobody else can buy the same stock at the same time.
                List<CartItem> items = lockCartItems(conn, userId);

                if (items.isEmpty()) {
                    throw new CheckoutException("Your cart is empty.");
                }

                // 2) Stock check: the purchase cannot be completed
                //    if the stock is insufficient.
                for (CartItem item : items) {
                    if (!item.hasEnoughStock()) {
                        throw new CheckoutException("Not enough stock for "
                                + item.getProductName() + ". Available: "
                                + item.getStockQuantity());
                    }
                }

                // 3) Check that the coupon is still usable (not used meanwhile).
                if (coupon != null) {
                    lockCoupon(conn, userId, coupon);
                }

                // 4) Calculate totals (throws if coupon minimum is not reached).
                CartSummary summary;
                try {
                    summary = new CartSummary(items, coupon, ShippingPolicy.load());
                } catch (IllegalArgumentException e) {
                    throw new CheckoutException(e.getMessage());
                }

                // 5) Create the order and its items.
                int orderId = insertOrder(conn, userId, summary);
                insertOrderItems(conn, orderId, items);

                // 6) Decrease the stock of each product.
                decreaseStock(conn, items);

                // 7) Mark the coupon as used.
                if (coupon != null) {
                    execute(conn, "UPDATE coupons SET is_used = TRUE " +
                            "WHERE coupon_id = ?", coupon.getCouponId());
                }

                // 8) Empty the cart.
                execute(conn, "DELETE FROM cart_items WHERE user_id = ?", userId);

                // 9) Every completed purchase gives one wheel spin.
                execute(conn, "UPDATE users SET coupon_spins = coupon_spins + 1 " +
                        "WHERE user_id = ?", userId);

                conn.commit();
                return orderId;

            } catch (SQLException | CheckoutException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Reads the cart and locks the product rows (SELECT ... FOR UPDATE).
     *
     * @param conn open database connection (inside the transaction)
     * @param userId id of the user (users.user_id)
     * @return the cart items
     * @throws SQLException when a database operation fails
     * @throws CheckoutException when the purchase cannot be completed (empty cart, no stock, bad coupon)
     */
    private List<CartItem> lockCartItems(Connection conn, int userId)
            throws SQLException, CheckoutException {

        List<CartItem> items = new ArrayList<>();

        String sql = "SELECT c.product_id, c.quantity, p.seller_id, p.name, " +
                "p.price, p.vat_rate, p.stock_quantity, p.is_active " +
                "FROM cart_items c " +
                "JOIN products p ON c.product_id = p.product_id " +
                "WHERE c.user_id = ? " +
                "FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {

                    if (!rs.getBoolean("is_active")) {
                        throw new CheckoutException(rs.getString("name")
                                + " is no longer sold. Please remove it from your cart.");
                    }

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
     * Checks and locks the coupon row so it cannot be used twice.
     *
     * @param conn open database connection (inside the transaction)
     * @param userId id of the user (users.user_id)
     * @param coupon coupon to use, or null for no coupon
     * @throws SQLException when a database operation fails
     * @throws CheckoutException when the purchase cannot be completed (empty cart, no stock, bad coupon)
     */
    private void lockCoupon(Connection conn, int userId, Coupon coupon)
            throws SQLException, CheckoutException {

        String sql = "SELECT coupon_id FROM coupons " +
                "WHERE coupon_id = ? AND user_id = ? AND is_used = FALSE " +
                "AND (expires_at IS NULL OR expires_at > NOW()) " +
                "FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, coupon.getCouponId());
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new CheckoutException("Coupon "
                            + coupon.getCode() + " cannot be used.");
                }
            }
        }
    }

    /**
     * Inserts the order row and returns its generated id.
     *
     * @param conn open database connection (inside the transaction)
     * @param userId id of the user (users.user_id)
     * @param summary calculated order totals
     * @return the new order id
     * @throws SQLException when a database operation fails
     */
    private int insertOrder(Connection conn, int userId, CartSummary summary)
            throws SQLException {

        String sql = "INSERT INTO orders (user_id, subtotal, vat_total, " +
                "discount_amount, shipping_fee, total_amount, coupon_id, " +
                "payment_method, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'COD', 'DELIVERED')";

        try (PreparedStatement stmt = conn.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setBigDecimal(2, summary.getSubtotal());
            stmt.setBigDecimal(3, summary.getVatTotal());
            stmt.setBigDecimal(4, summary.getDiscount());
            stmt.setBigDecimal(5, summary.getShippingFee());
            stmt.setBigDecimal(6, summary.getTotal());

            if (summary.getCoupon() == null) {
                stmt.setNull(7, Types.INTEGER);
            } else {
                stmt.setInt(7, summary.getCoupon().getCouponId());
            }

            stmt.executeUpdate();

            // The database creates order_id (AUTO_INCREMENT); we read it back.
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /**
     * Product name, price and VAT are copied into order_items,
     * so the order history stays correct even if the seller
     * changes the product later.
     *
     * @param conn open database connection (inside the transaction)
     * @param orderId id of the order
     * @param items items in the cart
     * @throws SQLException when a database operation fails
     */
    private void insertOrderItems(Connection conn, int orderId,
                                  List<CartItem> items) throws SQLException {

        String sql = "INSERT INTO order_items (order_id, product_id, " +
                "seller_id, product_name, unit_price, vat_rate, " +
                "quantity, line_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (CartItem item : items) {
                stmt.setInt(1, orderId);
                stmt.setInt(2, item.getProductId());
                stmt.setInt(3, item.getSellerId());
                stmt.setString(4, item.getProductName());
                stmt.setBigDecimal(5, item.getUnitPrice());
                stmt.setBigDecimal(6, item.getVatRate());
                stmt.setInt(7, item.getQuantity());
                stmt.setBigDecimal(8, item.getLineTotal());
                stmt.addBatch();
            }

            stmt.executeBatch();
        }
    }

    /**
     * Decreases the stock of every product in the order.
     *
     * @param conn open database connection (inside the transaction)
     * @param items items in the cart
     * @throws SQLException when a database operation fails
     * @throws CheckoutException when the purchase cannot be completed (empty cart, no stock, bad coupon)
     */
    private void decreaseStock(Connection conn, List<CartItem> items)
            throws SQLException, CheckoutException {

        // "stock_quantity >= ?" is an extra safety check:
        // stock can never go below zero.
        String sql = "UPDATE products " +
                "SET stock_quantity = stock_quantity - ? " +
                "WHERE product_id = ? AND stock_quantity >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (CartItem item : items) {
                stmt.setInt(1, item.getQuantity());
                stmt.setInt(2, item.getProductId());
                stmt.setInt(3, item.getQuantity());

                if (stmt.executeUpdate() == 0) {
                    throw new CheckoutException("Not enough stock for "
                            + item.getProductName() + ".");
                }
            }
        }
    }

    /**
     * Runs an UPDATE/DELETE with one integer parameter.
     *
     * @param conn open database connection (inside the transaction)
     * @param sql SQL with one ? parameter
     * @param id row id
     * @throws SQLException when a database operation fails
     */
    private void execute(Connection conn, String sql, int id)
            throws SQLException {

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
