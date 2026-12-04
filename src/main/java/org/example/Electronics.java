package org.example;

import java.math.BigDecimal;

/**
 * Represents electronic products.
 */
public class Electronics extends Product {

    public Electronics(int productId, int sellerId, String name,
                       String description, BigDecimal price,
                       BigDecimal vatRate, ProductCondition condition,
                       int stockQuantity, double rating) {

        super(productId, sellerId, name, description, price,
                vatRate, condition, stockQuantity, rating);
    }

    @Override
    public Category getCategory() {
        return Category.ELECTRONICS;
    }
}