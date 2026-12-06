package org.example;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Wheel of fortune for winning coupons.
 * Every completed purchase gives the user one spin (users.coupon_spins).
 * Spinning uses one right and creates a coupon for the user.
 */
public class CouponWheel {

    /** Coupons are valid for 30 days after they are won. */
    private static final int VALID_DAYS = 30;

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    /**
     * One slice of the wheel.
     *
     * @param type    PERCENTAGE or FIXED
     * @param value   discount value (percent or TL)
     * @param minCart minimum cart total needed to use the coupon
     */
    private record Prize(String type, BigDecimal value, BigDecimal minCart) {

        String label() {
            return type.equals("PERCENTAGE")
                    ? "%" + value.stripTrailingZeros().toPlainString()
                    : value.stripTrailingZeros().toPlainString() + " TL";
        }
    }

    private static final Prize[] PRIZES = {
            new Prize("PERCENTAGE", new BigDecimal("5"), BigDecimal.ZERO),
            new Prize("FIXED", new BigDecimal("50"), new BigDecimal("300")),
            new Prize("PERCENTAGE", new BigDecimal("10"), BigDecimal.ZERO),
            new Prize("FIXED", new BigDecimal("100"), new BigDecimal("500")),
            new Prize("PERCENTAGE", new BigDecimal("15"), new BigDecimal("1000")),
            new Prize("FIXED", new BigDecimal("150"), new BigDecimal("1000"))
    };

    private final SecureRandom random = new SecureRandom();
    private final CouponDAO couponDAO = new CouponDAO();

    /**
     * Shows the menu.
     *
     * @param user the logged-in user
     * @param input shared console input helper
     */
    public void show(User user, InputHelper input) {

        while (true) {

            System.out.println(ConsoleColors.CYAN +
                    "\n=== COUPONS ===" + ConsoleColors.RESET);

            System.out.println("1. Spin the wheel");
            System.out.println("2. My coupons");
            System.out.println("0. Back");

            int choice = input.readInt("Your choice: ");

            try {
                switch (choice) {
                    case 1:
                        spinWheel(user.getId());
                        break;

                    case 2:
                        showCoupons(user.getId());
                        break;

                    case 0:
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (SQLException e) {
                System.out.println(ConsoleColors.RED + "Database error: "
                        + e.getMessage() + ConsoleColors.RESET);
            }
        }
    }

    /**
     * Returns how many wheel spins the user has.
     *
     * @param userId id of the user (users.user_id)
     * @return number of spins
     * @throws SQLException when a database operation fails
     */
    public int getRemainingSpins(int userId) throws SQLException {

        String sql = "SELECT coupon_spins FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("coupon_spins") : 0;
            }
        }
    }

    /**
     * Spins the wheel if the user has a spin left.
     *
     * @param userId id of the user (users.user_id)
     * @throws SQLException when a database operation fails
     */
    private void spinWheel(int userId) throws SQLException {

        int spins = getRemainingSpins(userId);

        if (spins == 0) {
            System.out.println(ConsoleColors.YELLOW
                    + "You have no spins. Complete a purchase to win one!"
                    + ConsoleColors.RESET);
            return;
        }

        System.out.println("You have " + spins + " spin(s).");

        Prize prize = PRIZES[random.nextInt(PRIZES.length)];
        Coupon coupon = saveWonCoupon(userId, prize);

        if (coupon == null) {
            System.out.println(ConsoleColors.YELLOW
                    + "You have no spins left." + ConsoleColors.RESET);
            return;
        }

        animate(prize);

        System.out.println(ConsoleColors.GREEN + ConsoleColors.BOLD
                + "You won: " + coupon + ConsoleColors.RESET);
        System.out.println("Use this code at checkout.");
    }

    /**
     * Uses one spin and creates the coupon in one transaction,
     * so a spin is never lost without a coupon (or the opposite).
     *
     * @param userId id of the user (users.user_id)
     * @param prize the prize won on the wheel
     * @return the new coupon, or null if the user had no spin
     * @throws SQLException when a database operation fails
     */
    private Coupon saveWonCoupon(int userId, Prize prize) throws SQLException {

        String useSpin = "UPDATE users SET coupon_spins = coupon_spins - 1 " +
                "WHERE user_id = ? AND coupon_spins > 0";

        // The oldest order of the user that has not given a coupon yet.
        // LEFT JOIN keeps orders that have no matching coupon (c.* is NULL).
        String findOrder = "SELECT o.order_id FROM orders o " +
                "LEFT JOIN coupons c ON c.earned_from_order_id = o.order_id " +
                "WHERE o.user_id = ? AND c.coupon_id IS NULL " +
                "ORDER BY o.order_id LIMIT 1";

        String insert = "INSERT INTO coupons (user_id, code, discount_type, " +
                "discount_value, min_cart_total, earned_from_order_id, expires_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect()) {

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt = conn.prepareStatement(useSpin)) {
                    stmt.setInt(1, userId);

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return null;
                    }
                }

                Integer orderId = null;

                try (PreparedStatement stmt = conn.prepareStatement(findOrder)) {
                    stmt.setInt(1, userId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            orderId = rs.getInt("order_id");
                        }
                    }
                }

                String code = generateCode();
                LocalDateTime expiresAt = LocalDateTime.now().plusDays(VALID_DAYS)
                        .withNano(0);
                int couponId;

                try (PreparedStatement stmt = conn.prepareStatement(insert,
                        Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setInt(1, userId);
                    stmt.setString(2, code);
                    stmt.setString(3, prize.type());
                    stmt.setBigDecimal(4, prize.value());
                    stmt.setBigDecimal(5, prize.minCart());

                    if (orderId == null) {
                        stmt.setNull(6, Types.INTEGER);
                    } else {
                        stmt.setInt(6, orderId);
                    }

                    stmt.setTimestamp(7, Timestamp.valueOf(expiresAt));
                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        keys.next();
                        couponId = keys.getInt(1);
                    }
                }

                conn.commit();

                return prize.type().equals("PERCENTAGE")
                        ? new PercentageCoupon(couponId, code, prize.value(),
                        prize.minCart(), expiresAt)
                        : new FixedAmountCoupon(couponId, code, prize.value(),
                        prize.minCart(), expiresAt);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Prints the usable coupons of the user.
     *
     * @param userId id of the user (users.user_id)
     * @throws SQLException when a database operation fails
     */
    private void showCoupons(int userId) throws SQLException {

        List<Coupon> coupons = couponDAO.getAvailableCoupons(userId);

        System.out.println("Remaining spins: " + getRemainingSpins(userId));

        if (coupons.isEmpty()) {
            System.out.println("You have no usable coupons.");
            return;
        }

        for (Coupon coupon : coupons) {
            System.out.println("- " + coupon);
        }
    }

    /**
     * Random code like CARK-7K2Q9A. The column is UNIQUE, and with
     * 32^6 possible codes a collision is practically impossible.
     *
     * @return code like CARK-7K2Q9A
     */
    private String generateCode() {

        StringBuilder code = new StringBuilder("CARK-");

        for (int i = 0; i < 6; i++) {
            code.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }

        return code.toString();
    }

    /**
     * Shows the wheel turning and stopping on the prize.
     *
     * @param prize the prize won on the wheel
     */
    private void animate(Prize prize) {

        int target = 0;
        for (int i = 0; i < PRIZES.length; i++) {
            if (PRIZES[i] == prize) {
                target = i;
            }
        }

        // Two full turns, then stop on the prize.
        int steps = PRIZES.length * 2 + target;

        System.out.print(ConsoleColors.PURPLE + "Spinning: ");

        for (int i = 0; i <= steps; i++) {
            String label = PRIZES[i % PRIZES.length].label();
            System.out.print("\rSpinning: [ " + label + " ]      ");
            System.out.flush();

            try {
                Thread.sleep(60 + i * 12L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println(ConsoleColors.RESET);
    }
}
