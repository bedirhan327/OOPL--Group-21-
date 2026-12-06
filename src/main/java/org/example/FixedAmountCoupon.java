package org.example;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Coupon that gives a fixed amount discount, e.g. 100 TL.
 */
public class FixedAmountCoupon extends Coupon {

    /**
     * Creates a fixed amount coupon.
     *
     * @param couponId coupons.coupon_id
     * @param code coupon code
     * @param amount cart total with VAT
     * @param minCartTotal minimum cart total, 0 for none
     * @param expiresAt expiry time, or null for no expiry
     */
    public FixedAmountCoupon(int couponId, String code, BigDecimal amount,
                             BigDecimal minCartTotal, LocalDateTime expiresAt) {

        super(couponId, code, amount, minCartTotal, expiresAt);
    }

    /**
     * Discount = the fixed amount, but never more than the cart total.
     *
     * @param amount cart total with VAT
     * @return the discount amount
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        // The discount cannot make the total negative.
        return getDiscountValue().min(amount);
    }

    /**
     * Returns a text like "100 TL off".
     *
     * @return short text like "%10 off"
     */
    @Override
    public String describe() {
        return getDiscountValue() + " TL off";
    }

    /**
     * Returns the database value of this coupon type.
     *
     * @return PERCENTAGE or FIXED
     */
    @Override
    public String getDiscountType() {
        return "FIXED";
    }
}
