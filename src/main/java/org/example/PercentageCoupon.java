package org.example;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Coupon that gives a percentage discount, e.g. %10.
 */
public class PercentageCoupon extends Coupon {

    /**
     * Creates a percentage coupon.
     *
     * @param couponId coupons.coupon_id
     * @param code coupon code
     * @param percentage discount percentage (1-100)
     * @param minCartTotal minimum cart total, 0 for none
     * @param expiresAt expiry time, or null for no expiry
     */
    public PercentageCoupon(int couponId, String code, BigDecimal percentage,
                            BigDecimal minCartTotal, LocalDateTime expiresAt) {

        super(couponId, code, percentage, minCartTotal, expiresAt);

        if (percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percentage cannot exceed 100.");
        }
    }

    /**
     * Discount = amount * percentage / 100.
     *
     * @param amount cart total with VAT
     * @return the discount amount
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(getDiscountValue())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Returns a text like "%10 off".
     *
     * @return short text like "%10 off"
     */
    @Override
    public String describe() {
        return "%" + getDiscountValue().stripTrailingZeros().toPlainString() + " off";
    }

    /**
     * Returns the database value of this coupon type.
     *
     * @return PERCENTAGE or FIXED
     */
    @Override
    public String getDiscountType() {
        return "PERCENTAGE";
    }
}
