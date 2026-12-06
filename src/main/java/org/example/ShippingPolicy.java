package org.example;

import java.math.BigDecimal;
import java.sql.*;

/**
 * Shipping fee rules. The values are read from the app_settings table,
 * so they can be changed without changing the code.
 */
public class ShippingPolicy {

    private static final BigDecimal DEFAULT_FEE = new BigDecimal("49.90");
    private static final BigDecimal DEFAULT_THRESHOLD = new BigDecimal("750.00");

    private final BigDecimal fee;
    private final BigDecimal freeShippingThreshold;

    /**
     * Creates the shipping rules.
     *
     * @param fee standard shipping fee
     * @param freeShippingThreshold amount for free shipping
     */
    public ShippingPolicy(BigDecimal fee, BigDecimal freeShippingThreshold) {
        this.fee = fee;
        this.freeShippingThreshold = freeShippingThreshold;
    }

    /**
     * Loads the shipping settings from the database.
     * Default values are used if a setting is missing.
     *
     * @return the shipping rules from app_settings
     * @throws SQLException when a database operation fails
     */
    public static ShippingPolicy load() throws SQLException {

        BigDecimal fee = DEFAULT_FEE;
        BigDecimal threshold = DEFAULT_THRESHOLD;

        String sql = "SELECT setting_key, setting_value FROM app_settings " +
                "WHERE setting_key IN ('SHIPPING_FEE', 'FREE_SHIPPING_THRESHOLD')";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                BigDecimal value = new BigDecimal(rs.getString("setting_value"));

                if (rs.getString("setting_key").equals("SHIPPING_FEE")) {
                    fee = value;
                } else {
                    threshold = value;
                }
            }
        }

        return new ShippingPolicy(fee, threshold);
    }

    /**
     * Shipping is free when the amount (with VAT, after the discount)
     * reaches the threshold.
     *
     * @param amount cart total with VAT
     * @return the amount
     */
    public BigDecimal calculateFee(BigDecimal amount) {
        if (amount.compareTo(freeShippingThreshold) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return fee;
    }

    /** @return the standard shipping fee */
    public BigDecimal getFee() {
        return fee;
    }

    /** @return the free shipping threshold */
    public BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }
}
