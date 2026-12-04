package org.example;

import java.math.BigDecimal;

/**
 * Represents stationery and office products.
 */
public class StationeryOffice extends Product {

    public StationeryOffice(int productId, int sellerId, String name,
                            String description, BigDecimal price,
                            BigDecimal vatRate, ProductCondition condition,
                            int stockQuantity, double rating) {

        super(productId, sellerId, name, description, price,
                vatRate, condition, stockQuantity, rating);
    }

    @Override
    public Category getCategory() {
        return Category.STATIONERY_OFFICE;
    }
}