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

        animate(prize, coupon.getCode());

        System.out.println("Use this code at checkout. "
                + "You can see it again under \"My coupons\".");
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
     * Plays the wheel animation: the highlight runs over all prizes,
     * slows down, stops on the won prize, blinks and shows a ticket.
     *
     * @param prize the prize that was won
     * @param code the code of the new coupon
     */
    private void animate(Prize prize, String code) {

        int target = 0;
        for (int i = 0; i < PRIZES.length; i++) {
            if (PRIZES[i] == prize) {
                target = i;
            }
        }

        System.out.println();
        System.out.println(ConsoleColors.PURPLE + ConsoleColors.BOLD
                + "  *  *  *   WHEEL OF FORTUNE   *  *  *"
                + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE
                + "  The wheel is spinning..." + ConsoleColors.RESET);

        // Three full turns, then stop on the prize. The delay grows,
        // so the wheel starts fast and slows down like a real wheel.
        int steps = PRIZES.length * 3 + target;

        for (int i = 0; i <= steps; i++) {
            System.out.print("\r" + wheelLine(i % PRIZES.length, true));
            System.out.flush();
            pause(30 + (long) i * i / 2);
        }

        // Blink the winning slot three times.
        for (int i = 0; i < 3; i++) {
            pause(250);
            System.out.print("\r" + wheelLine(target, false));
            System.out.flush();
            pause(250);
            System.out.print("\r" + wheelLine(target, true));
            System.out.flush();
        }

        System.out.println();
        System.out.println();
        printTicket(prize, code);
    }

    /**
     * Builds one line of the wheel with the given slot highlighted.
     *
     * @param highlight index of the highlighted prize
     * @param on false to draw the highlighted slot hidden (for blinking)
     * @return the line to print
     */
    private String wheelLine(int highlight, boolean on) {

        StringBuilder line = new StringBuilder("  ");

        for (int i = 0; i < PRIZES.length; i++) {
            String label = String.format("%-6s", PRIZES[i].label());

            if (i == highlight) {
                line.append(on
                        ? ConsoleColors.YELLOW + ConsoleColors.BOLD
                          + ">>" + label + "<<" + ConsoleColors.RESET
                        : "  " + " ".repeat(label.length()) + "  ");
            } else {
                line.append(ConsoleColors.CYAN + " [" + label + "] "
                        + ConsoleColors.RESET);
            }
        }

        return line.toString();
    }

    /**
     * Prints the won coupon inside a ticket frame.
     *
     * @param prize the prize that was won
     * @param code the coupon code
     */
    private void printTicket(Prize prize, String code) {

        String min = prize.minCart().signum() == 0
                ? "no minimum"
                : "min. cart " + prize.minCart().stripTrailingZeros()
                  .toPlainString() + " TL";

        String[] lines = {
                "  YOU WON " + prize.label() + " OFF!",
                "  Code : " + code,
                "  Rule : " + min,
                "  Valid: " + VALID_DAYS + " days"
        };

        int width = 0;
        for (String l : lines) {
            width = Math.max(width, l.length());
        }
        width += 2;

        String border = "+" + "-".repeat(width) + "+";

        System.out.println(ConsoleColors.GREEN + ConsoleColors.BOLD
                + "  *   .   *   .   *   .   *   .   *" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN + border);
        for (String l : lines) {
            System.out.println("|" + String.format("%-" + width + "s", l) + "|");
            pause(120);
        }
        System.out.println(border + ConsoleColors.RESET);
    }

    /**
     * Waits for the given time; used by the animation.
     *
     * @param millis time to wait in milliseconds
     */
    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
