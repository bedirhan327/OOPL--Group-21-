package org.example;

/**
 * Thrown when a purchase cannot be completed
 * (empty cart, not enough stock, invalid coupon...).
 */
public class CheckoutException extends Exception {

    public CheckoutException(String message) {
        super(message);
    }
}
