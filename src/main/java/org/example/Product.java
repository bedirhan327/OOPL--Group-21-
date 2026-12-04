package org.example;

import java.math.BigDecimal;

/**
 * Base class for all products.
 */
public abstract class Product {

    private int productId;
    private int sellerId;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal vatRate;
    private ProductCondition condition;
    private int stockQuantity;
    private double rating;

    public Product(int productId, int sellerId, String name,
                   String description, BigDecimal price,
                   BigDecimal vatRate, ProductCondition condition,
                   int stockQuantity, double rating) {

        this.productId = productId;
        this.sellerId = sellerId;
        this.description = description;
        this.condition = condition;
        this.rating = rating;

        setName(name);
        setPrice(price);
        setVatRate(vatRate);
        setStockQuantity(stockQuantity);
    }

    public abstract Category getCategory();

    public int getProductId() {
        return productId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public ProductCondition getCondition() {
        return condition;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public double getRating() {
        return rating;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid price.");
        }
        this.price = price;
    }

    public void setVatRate(BigDecimal vatRate) {
        if (vatRate == null || vatRate.signum() < 0 ||
                vatRate.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Invalid VAT rate.");
        }
        this.vatRate = vatRate;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCondition(ProductCondition condition) {
        this.condition = condition;
    }
}