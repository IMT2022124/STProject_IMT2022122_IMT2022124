package com.ecommerce.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Product Unit Tests")
class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("P001", "Laptop", "Gaming Laptop", 
                             new BigDecimal("75000.00"), "Electronics", 50, 2.5);
    }

    @Test
    @DisplayName("Test product creation with all fields")
    void testProductCreation() {
        assertEquals("P001", product.getProductId());
        assertEquals("Laptop", product.getName());
        assertEquals(new BigDecimal("75000.00"), product.getPrice());
        assertEquals(50, product.getStockQuantity());
        assertTrue(product.isActive());
    }

    @Test
    @DisplayName("Test product availability when active and in stock")
    void testIsAvailableWhenActiveAndInStock() {
        assertTrue(product.isAvailable());
    }

    @Test
    @DisplayName("Test product not available when inactive")
    void testIsAvailableWhenInactive() {
        product.setActive(false);
        assertFalse(product.isAvailable());
    }

    @Test
    @DisplayName("Test product not available when out of stock")
    void testIsAvailableWhenOutOfStock() {
        product.setStockQuantity(0);
        assertFalse(product.isAvailable());
    }

    @Test
    @DisplayName("Test hasStock with sufficient quantity")
    void testHasStockWithSufficientQuantity() {
        assertTrue(product.hasStock(30));
        assertTrue(product.hasStock(50));
    }

    @Test
    @DisplayName("Test hasStock with insufficient quantity")
    void testHasStockWithInsufficientQuantity() {
        assertFalse(product.hasStock(51));
        assertFalse(product.hasStock(100));
    }

    @Test
    @DisplayName("Test hasStock with zero or negative quantity")
    void testHasStockWithInvalidQuantity() {
        assertFalse(product.hasStock(0));
        assertFalse(product.hasStock(-5));
    }

    @Test
    @DisplayName("Test reduceStock successfully")
    void testReduceStockSuccessfully() {
        product.reduceStock(20);
        assertEquals(30, product.getStockQuantity());
    }

    @Test
    @DisplayName("Test reduceStock with exact quantity")
    void testReduceStockWithExactQuantity() {
        product.reduceStock(50);
        assertEquals(0, product.getStockQuantity());
    }

    @Test
    @DisplayName("Test reduceStock throws exception for negative quantity")
    void testReduceStockThrowsExceptionForNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> product.reduceStock(-5));
    }

    @Test
    @DisplayName("Test reduceStock throws exception for zero quantity")
    void testReduceStockThrowsExceptionForZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> product.reduceStock(0));
    }

    @Test
    @DisplayName("Test reduceStock throws exception for insufficient stock")
    void testReduceStockThrowsExceptionForInsufficientStock() {
        assertThrows(IllegalStateException.class, () -> product.reduceStock(51));
    }

    @Test
    @DisplayName("Test increaseStock successfully")
    void testIncreaseStockSuccessfully() {
        product.increaseStock(25);
        assertEquals(75, product.getStockQuantity());
    }

    @Test
    @DisplayName("Test increaseStock throws exception for negative quantity")
    void testIncreaseStockThrowsExceptionForNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> product.increaseStock(-5));
    }

    @Test
    @DisplayName("Test increaseStock throws exception for zero quantity")
    void testIncreaseStockThrowsExceptionForZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> product.increaseStock(0));
    }

    @Test
    @DisplayName("Test calculateShippingCost for zero weight")
    void testCalculateShippingCostForZeroWeight() {
        Product lightProduct = new Product("P002", "Sticker", new BigDecimal("10.00"), 100);
        lightProduct.setWeight(0);
        assertEquals(new BigDecimal("0"), lightProduct.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for weight <= 1kg")
    void testCalculateShippingCostForLightWeight() {
        Product lightProduct = new Product("P002", "Book", new BigDecimal("500.00"), 100);
        lightProduct.setWeight(0.8);
        assertEquals(new BigDecimal("5.00"), lightProduct.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for weight <= 5kg")
    void testCalculateShippingCostForMediumWeight() {
        Product mediumProduct = new Product("P003", "Tablet", new BigDecimal("25000.00"), 30);
        mediumProduct.setWeight(3.0);
        assertEquals(new BigDecimal("10.00"), mediumProduct.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for weight <= 10kg")
    void testCalculateShippingCostForHeavyWeight() {
        Product heavyProduct = new Product("P004", "Monitor", new BigDecimal("15000.00"), 20);
        heavyProduct.setWeight(8.0);
        assertEquals(new BigDecimal("15.00"), heavyProduct.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for weight > 10kg")
    void testCalculateShippingCostForVeryHeavyWeight() {
        Product veryHeavyProduct = new Product("P005", "Refrigerator", new BigDecimal("30000.00"), 10);
        veryHeavyProduct.setWeight(50.0);
        assertEquals(new BigDecimal("25.00"), veryHeavyProduct.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for boundary weight exactly 1kg")
    void testCalculateShippingCostForBoundaryWeight1kg() {
        Product product1kg = new Product("P006", "Item", new BigDecimal("1000.00"), 50);
        product1kg.setWeight(1.0);
        assertEquals(new BigDecimal("5.00"), product1kg.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for boundary weight exactly 5kg")
    void testCalculateShippingCostForBoundaryWeight5kg() {
        Product product5kg = new Product("P007", "Item", new BigDecimal("2000.00"), 40);
        product5kg.setWeight(5.0);
        assertEquals(new BigDecimal("10.00"), product5kg.calculateShippingCost());
    }

    @Test
    @DisplayName("Test calculateShippingCost for boundary weight exactly 10kg")
    void testCalculateShippingCostForBoundaryWeight10kg() {
        Product product10kg = new Product("P008", "Item", new BigDecimal("3000.00"), 30);
        product10kg.setWeight(10.0);
        assertEquals(new BigDecimal("15.00"), product10kg.calculateShippingCost());
    }

    @Test
    @DisplayName("Test product equality based on productId")
    void testProductEquality() {
        Product product1 = new Product("P001", "Laptop", new BigDecimal("75000.00"), 50);
        Product product2 = new Product("P001", "Desktop", new BigDecimal("60000.00"), 30);
        assertEquals(product1, product2);
    }

    @Test
    @DisplayName("Test product inequality")
    void testProductInequality() {
        Product product1 = new Product("P001", "Laptop", new BigDecimal("75000.00"), 50);
        Product product2 = new Product("P002", "Laptop", new BigDecimal("75000.00"), 50);
        assertNotEquals(product1, product2);
    }

    @Test
    @DisplayName("Test product hashCode consistency")
    void testProductHashCode() {
        Product product1 = new Product("P001", "Laptop", new BigDecimal("75000.00"), 50);
        Product product2 = new Product("P001", "Desktop", new BigDecimal("60000.00"), 30);
        assertEquals(product1.hashCode(), product2.hashCode());
    }

    @Test
    @DisplayName("Test product toString")
    void testProductToString() {
        String toString = product.toString();
        assertTrue(toString.contains("P001"));
        assertTrue(toString.contains("Laptop"));
    }
}
