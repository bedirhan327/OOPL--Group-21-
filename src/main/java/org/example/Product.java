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

    /**
     * Creates a product with its basic information.
     *
     * @param productId the product ID
     * @param sellerId the seller ID
     * @param name the product name
     * @param description the product description
     * @param price the price without VAT
     * @param vatRate the VAT percentage
     * @param condition the product condition
     * @param stockQuantity the available quantity
     * @param rating the average rating
     * @throws IllegalArgumentException if the name, price,
     * VAT rate or stock is invalid
     */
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

    /**
     * Returns the category of the product.
     *
     * @return the product category
     */
    public abstract Category getCategory();

    /**
     * Returns the product ID.
     *
     * @return the product ID
     */
    public int getProductId() {
        return productId;
    }

    /**
     * Returns the seller ID.
     *
     * @return the seller ID
     */
    public int getSellerId() {
        return sellerId;
    }

    /**
     * Returns the product name.
     *
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the product description.
     *
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the price without VAT.
     *
     * @return the price without VAT
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Returns the VAT percentage.
     *
     * @return the VAT percentage
     */
    public BigDecimal getVatRate() {
        return vatRate;
    }

    /**
     * Returns the product condition.
     *
     * @return the product condition
     */
    public ProductCondition getCondition() {
        return condition;
    }

    /**
     * Returns the available stock quantity.
     *
     * @return the stock quantity
     */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Returns the average rating.
     *
     * @return the average rating
     */
    public double getRating() {
        return rating;
    }

    /**
     * Updates the product name.
     *
     * @param name the new product name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name;
    }

    /**
     * Updates the product price.
     *
     * @param price the new price without VAT
     * @throws IllegalArgumentException if the price is null or negative
     */
    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid price.");
        }
        this.price = price;
    }

    /**
     * Updates the VAT percentage.
     *
     * @param vatRate the new VAT percentage
     * @throws IllegalArgumentException if the rate is null or outside 0 to 100
     */
    public void setVatRate(BigDecimal vatRate) {
        if (vatRate == null || vatRate.signum() < 0 ||
                vatRate.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Invalid VAT rate.");
        }
        this.vatRate = vatRate;
    }

    /**
     * Updates the stock quantity.
     *
     * @param stockQuantity the new stock quantity
     * @throws IllegalArgumentException if the quantity is negative
     */
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    /**
     * Updates the product description.
     *
     * @param description the new product description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Updates the product condition.
     *
     * @param condition the new product condition
     */
    public void setCondition(ProductCondition condition) {
        this.condition = condition;
    }
}