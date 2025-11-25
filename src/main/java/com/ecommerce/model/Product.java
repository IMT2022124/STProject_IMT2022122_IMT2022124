package com.ecommerce.model;

import java.math.BigDecimal;
import java.util.Objects;

//Represents a product in the e-commerce system.
public class Product {
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private int stockQuantity;
    private double weight; // in kg
    private boolean active;

    public Product() {
    }

    public Product(String productId, String name, BigDecimal price, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.active = true;
    }

    public Product(String productId, String name, String description, BigDecimal price, 
                   String category, int stockQuantity, double weight) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.weight = weight;
        this.active = true;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    //Checks if the product is available for purchase.
    public boolean isAvailable() {
        return active && stockQuantity > 0;
    }

    //Checks if sufficient stock is available.
    public boolean hasStock(int quantity) {
        return stockQuantity >= quantity && quantity > 0;
    }

    //Reduces stock quantity by the specified amount.
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (stockQuantity < quantity) {
            throw new IllegalStateException("Insufficient stock available");
        }
        stockQuantity -= quantity;
    }

    //Increases stock quantity by the specified amount.
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        stockQuantity += quantity;
    }

    //Calculates shipping cost based on weight.
    public BigDecimal calculateShippingCost() {
        if (weight <= 0) {
            return BigDecimal.ZERO;
        } else if (weight <= 1.0) {
            return new BigDecimal("5.00");
        } else if (weight <= 5.0) {
            return new BigDecimal("10.00");
        } else if (weight <= 10.0) {
            return new BigDecimal("15.00");
        } else {
            return new BigDecimal("25.00");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(productId, product.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", active=" + active +
                '}';
    }
}
