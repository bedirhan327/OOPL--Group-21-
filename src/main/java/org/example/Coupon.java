package org.example;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Base class for discount coupons.
 * A coupon belongs to one user and can be used only once.
 * Subclasses decide how the discount is calculated (polymorphism).
 */
public abstract class Coupon {

    private final int couponId;
    private final String code;
    private final BigDecimal discountValue;
    private final BigDecimal minCartTotal;
    private final LocalDateTime expiresAt;

    public Coupon(int couponId, String code, BigDecimal discountValue,
                  BigDecimal minCartTotal, LocalDateTime expiresAt) {

        if (discountValue == null || discountValue.signum() <= 0) {
            throw new IllegalArgumentException("Invalid discount value.");
        }

        this.couponId = couponId;
        this.code = code;
        this.discountValue = discountValue;
        this.minCartTotal = minCartTotal == null ? BigDecimal.ZERO : minCartTotal;
        this.expiresAt = expiresAt;
    }

    /**
     * Calculates the discount for the given amount (cart total with VAT).
     * The discount can never be bigger than the amount.
     */
    public abstract BigDecimal calculateDiscount(BigDecimal amount);

    /**
     * Short text such as "%10 off" or "100 TL off".
     */
    public abstract String describe();

    /**
     * Value stored in the coupons.discount_type column.
     */
    public abstract String getDiscountType();

    /**
     * A coupon can be used if the cart reaches its minimum total.
     */
    public boolean isApplicable(BigDecimal amount) {
        return amount.compareTo(minCartTotal) >= 0;
    }

    public int getCouponId() {
        return couponId;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public BigDecimal getMinCartTotal() {
        return minCartTotal;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    @Override
    public String toString() {
        String text = code + " - " + describe();

        if (minCartTotal.signum() > 0) {
            text += " (min. cart " + minCartTotal + " TL)";
        }

        if (expiresAt != null) {
            text += " - valid until " + expiresAt.toLocalDate();
        }

        return text;
    }
}
