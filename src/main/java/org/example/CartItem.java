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

    public int getProductId() {
        return productId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * unit price * quantity (without VAT).
     */
    public BigDecimal getNetTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * VAT of this line = net total * vat rate / 100.
     */
    public BigDecimal getVatAmount() {
        return getNetTotal().multiply(vatRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Line total with VAT.
     */
    public BigDecimal getLineTotal() {
        return getNetTotal().add(getVatAmount());
    }

    public boolean hasEnoughStock() {
        return quantity <= stockQuantity;
    }
}
