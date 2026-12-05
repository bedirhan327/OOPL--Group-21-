package org.example;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Coupon that gives a percentage discount, e.g. %10.
 */
public class PercentageCoupon extends Coupon {

    public PercentageCoupon(int couponId, String code, BigDecimal percentage,
                            BigDecimal minCartTotal, LocalDateTime expiresAt) {

        super(couponId, code, percentage, minCartTotal, expiresAt);

        if (percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percentage cannot exceed 100.");
        }
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(getDiscountValue())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return "%" + getDiscountValue().stripTrailingZeros().toPlainString() + " off";
    }

    @Override
    public String getDiscountType() {
        return "PERCENTAGE";
    }
}
