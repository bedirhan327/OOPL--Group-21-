package org.example;

import java.math.BigDecimal;
import java.util.List;

/**
 * Calculates the totals of a cart.
 *
 * total = subtotal + VAT - coupon discount + shipping fee
 *
 * The coupon discount is applied to the amount with VAT.
 * Shipping is free if the amount after the discount reaches the threshold.
 */
public class CartSummary {

    private final List<CartItem> items;
    private final Coupon coupon;
    private final BigDecimal subtotal;
    private final BigDecimal vatTotal;
    private final BigDecimal discount;
    private final BigDecimal shippingFee;
    private final BigDecimal total;

    /**
     * Calculates all totals of the cart.
     *
     * @param items    items in the cart
     * @param coupon   coupon to use, or null when no coupon is used
     * @param shipping shipping fee rules
     * @throws IllegalArgumentException when the cart does not reach the
     *                                  coupon's minimum total
     */
    public CartSummary(List<CartItem> items, Coupon coupon,
                       ShippingPolicy shipping) {

        this.items = items;

        BigDecimal net = BigDecimal.ZERO.setScale(2);
        BigDecimal vat = BigDecimal.ZERO.setScale(2);

        for (CartItem item : items) {
            net = net.add(item.getNetTotal());
            vat = vat.add(item.getVatAmount());
        }

        this.subtotal = net;
        this.vatTotal = vat;

        BigDecimal withVat = net.add(vat);

        if (coupon != null && !coupon.isApplicable(withVat)) {
            throw new IllegalArgumentException("Coupon " + coupon.getCode()
                    + " needs a cart total of at least "
                    + coupon.getMinCartTotal() + " TL.");
        }

        this.coupon = coupon;
        this.discount = coupon == null
                ? BigDecimal.ZERO.setScale(2)
                : coupon.calculateDiscount(withVat);

        BigDecimal afterDiscount = withVat.subtract(discount);

        this.shippingFee = items.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : shipping.calculateFee(afterDiscount);

        this.total = afterDiscount.add(shippingFee);
    }

    /** @return the cart items */
    public List<CartItem> getItems() {
        return items;
    }

    /** @return the used coupon */
    public Coupon getCoupon() {
        return coupon;
    }

    /** @return the subtotal without VAT */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /** @return the total VAT */
    public BigDecimal getVatTotal() {
        return vatTotal;
    }

    /** @return the coupon discount */
    public BigDecimal getDiscount() {
        return discount;
    }

    /** @return the shipping fee */
    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    /** @return the final total */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Prints the summary to the console.
     */
    public void print() {

        System.out.println("------------------------------");
        System.out.println("Subtotal (without VAT): " + subtotal + " TL");
        System.out.println("VAT: " + vatTotal + " TL");

        if (coupon != null) {
            System.out.println("Coupon " + coupon.getCode() + " ("
                    + coupon.describe() + "): -" + discount + " TL");
        }

        if (shippingFee.signum() == 0) {
            System.out.println("Shipping: " + ConsoleColors.GREEN
                    + "FREE" + ConsoleColors.RESET);
        } else {
            System.out.println("Shipping: " + shippingFee + " TL");
        }

        System.out.println(ConsoleColors.BOLD + "TOTAL: " + total + " TL"
                + ConsoleColors.RESET);
    }
}
