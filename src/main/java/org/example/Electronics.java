package org.example;

import java.math.BigDecimal;

/**
 * Represents electronic products.
 */
public class Electronics extends Product {

    /**
     * Creates an electronic product.
     *
     * @param productId the product ID
     * @param sellerId the seller ID
     * @param name the product name
     * @param description the product description
     * @param price the price without VAT
     * @param vatRate the VAT percentage
     * @param condition the product condition
     * @param stockQuantity the available stock
     * @param rating the average rating
     * @throws IllegalArgumentException if product information is invalid
     */
    public Electronics(int productId, int sellerId, String name,
                       String description, BigDecimal price,
                       BigDecimal vatRate, ProductCondition condition,
                       int stockQuantity, double rating) {

        super(productId, sellerId, name, description, price,
                vatRate, condition, stockQuantity, rating);
    }

    /**
     * Returns the category of electronic products.
     *
     * @return the electronics category
     */
    @Override
    public Category getCategory() {
        return Category.ELECTRONICS;
    }
}