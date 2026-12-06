package org.example;

import java.math.BigDecimal;

/**
 * Represents stationery and office products.
 */
public class StationeryOffice extends Product {

    /**
     * Creates a stationery and office product.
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
    public StationeryOffice(int productId, int sellerId, String name,
                            String description, BigDecimal price,
                            BigDecimal vatRate, ProductCondition condition,
                            int stockQuantity, double rating) {

        super(productId, sellerId, name, description, price,
                vatRate, condition, stockQuantity, rating);
    }

    /**
     * Returns the category of stationery and office products.
     *
     * @return the stationery and office category
     */
    @Override
    public Category getCategory() {
        return Category.STATIONERY_OFFICE;
    }
}