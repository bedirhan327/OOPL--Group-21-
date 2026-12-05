package org.example;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Coupon that gives a fixed amount discount, e.g. 100 TL.
 */
public class FixedAmountCoupon extends Coupon {

    public FixedAmountCoupon(int couponId, String code, BigDecimal amount,
                             BigDecimal minCartTotal, LocalDateTime expiresAt) {

        super(couponId, code, amount, minCartTotal, expiresAt);
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        // The discount cannot make the total negative.
        return getDiscountValue().min(amount);
    }

    @Override
    public String describe() {
        return getDiscountValue() + " TL off";
    }

    @Override
    public String getDiscountType() {
        return "FIXED";
    }
}
