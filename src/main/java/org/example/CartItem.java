package org.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One product line in a customer's shopping cart.
 * Prices are taken from the products table (price is without VAT).
 */
public class CartItem {

    private final int productId;
    private final int sellerId;
    private final String productName;
    private final BigDecimal unitPrice;
    private final BigDecimal vatRate;
    private final int quantity;
    private final int stockQuantity;

    /**
     * Creates a cart line.
     *
     * @param productId id of the product (products.product_id)
     * @param sellerId id of the seller
     * @param productName name of the product
     * @param unitPrice price without VAT
     * @param vatRate VAT rate in percent
     * @param quantity number of items
     * @param stockQuantity current stock of the product
     */
    public CartItem(int productId, int sellerId, String productName,
                    BigDecimal unitPrice, BigDecimal vatRate,
                    int quantity, int stockQuantity) {

        this.productId = productId;
        this.sellerId = sellerId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.vatRate = vatRate;
        this.quantity = quantity;
        this.stockQuantity = stockQuantity;
    }

    /** @return the product id */
    public int getProductId() {
        return productId;
    }

    /** @return the seller id */
    public int getSellerId() {
        return sellerId;
    }

    /** @return the product name */
    public String getProductName() {
        return productName;
    }

    /** @return the unit price without VAT */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** @return the VAT rate in percent */
    public BigDecimal getVatRate() {
        return vatRate;
    }

    /** @return the quantity in the cart */
    public int getQuantity() {
        return quantity;
    }

    /** @return the current stock */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * unit price * quantity (without VAT).
     *
     * @return the amount
     */
    public BigDecimal getNetTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * VAT of this line = net total * vat rate / 100.
     *
     * @return the amount
     */
    public BigDecimal getVatAmount() {
        return getNetTotal().multiply(vatRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Line total with VAT.
     *
     * @return the amount
     */
    public BigDecimal getLineTotal() {
        return getNetTotal().add(getVatAmount());
    }

    /**
     * Checks if the stock is enough for the quantity in the cart.
     *
     * @return true if quantity is not more than the stock
     */
    public boolean hasEnoughStock() {
        return quantity <= stockQuantity;
    }
}
