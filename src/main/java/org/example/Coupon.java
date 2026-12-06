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

    /**
     * Creates a coupon. Called by the subclasses.
     *
     * @param couponId coupons.coupon_id
     * @param code coupon code
     * @param discountValue discount value
     * @param minCartTotal minimum cart total, 0 for none
     * @param expiresAt expiry time, or null for no expiry
     */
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
     *
     * @param amount cart total with VAT
     * @return the discount amount
     */
    public abstract BigDecimal calculateDiscount(BigDecimal amount);

    /**
     * Short text such as "%10 off" or "100 TL off".
     *
     * @return short text like "%10 off"
     */
    public abstract String describe();

    /**
     * Value stored in the coupons.discount_type column.
     *
     * @return PERCENTAGE or FIXED
     */
    public abstract String getDiscountType();

    /**
     * A coupon can be used if the cart reaches its minimum total.
     *
     * @param amount cart total with VAT
     * @return true if the amount reaches the minimum cart total
     */
    public boolean isApplicable(BigDecimal amount) {
        return amount.compareTo(minCartTotal) >= 0;
    }

    /** @return the coupon id */
    public int getCouponId() {
        return couponId;
    }

    /** @return the coupon code */
    public String getCode() {
        return code;
    }

    /** @return the discount value */
    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    /** @return the minimum cart total */
    public BigDecimal getMinCartTotal() {
        return minCartTotal;
    }

    /** @return the expiry time */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /** @return a readable description of the coupon */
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
