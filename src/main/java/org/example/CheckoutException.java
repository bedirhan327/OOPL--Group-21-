package org.example;

/**
 * Thrown when a purchase cannot be completed
 * (empty cart, not enough stock, invalid coupon...).
 */
public class CheckoutException extends Exception {

    /**
     * Creates the exception with a message for the user.
     *
     * @param message text to print
     */
    public CheckoutException(String message) {
        super(message);
    }
}
