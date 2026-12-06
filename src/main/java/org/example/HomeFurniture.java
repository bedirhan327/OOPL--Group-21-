package org.example;

import java.math.BigDecimal;

/**
 * Represents home and furniture products.
 */
public class HomeFurniture extends Product {

    /**
     * Creates a home and furniture product.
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
    public HomeFurniture(int productId, int sellerId, String name,
                         String description, BigDecimal price,
                         BigDecimal vatRate, ProductCondition condition,
                         int stockQuantity, double rating) {

        super(productId, sellerId, name, description, price,
                vatRate, condition, stockQuantity, rating);
    }

    /**
     * Returns the category of home and furniture products.
     *
     * @return the home and furniture category
     */
    @Override
    public Category getCategory() {
        return Category.HOME_FURNITURE;
    }
}