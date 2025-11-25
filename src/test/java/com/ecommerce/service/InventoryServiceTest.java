package com.ecommerce.service;

import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InventoryService Unit Tests")
class InventoryServiceTest {

    private InventoryService inventoryService;
    private Product product;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(10);
        product = new Product("P001", "Laptop", "Gaming Laptop",
                new BigDecimal("75000.00"), "Electronics", 50, 2.5);
    }

    @Test
    @DisplayName("Test addProduct successfully")
    void testAddProduct() {
        inventoryService.addProduct(product);
        assertTrue(inventoryService.productExists("P001"));
    }

    @Test
    @DisplayName("Test addProduct throws exception for null product")
    void testAddProductThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> inventoryService.addProduct(null));
    }

    @Test
    @DisplayName("Test addProduct throws exception for null productId")
    void testAddProductThrowsExceptionForNullId() {
        Product invalidProduct = new Product();
        assertThrows(IllegalArgumentException.class, () -> inventoryService.addProduct(invalidProduct));
    }

    @Test
    @DisplayName("Test addProduct throws exception for empty productId")
    void testAddProductThrowsExceptionForEmptyId() {
        Product invalidProduct = new Product();
        invalidProduct.setProductId("");
        assertThrows(IllegalArgumentException.class, () -> inventoryService.addProduct(invalidProduct));
    }

    @Test
    @DisplayName("Test removeProduct successfully")
    void testRemoveProduct() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.removeProduct("P001");
        assertTrue(result);
        assertFalse(inventoryService.productExists("P001"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"P999"})
    @DisplayName("Test removeProduct returns false for invalid productIds")
    void testRemoveProductForInvalidIds(String productId) {
        boolean result = inventoryService.removeProduct(productId);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test getProduct returns product when exists")
    void testGetProductWhenExists() {
        inventoryService.addProduct(product);
        Optional<Product> result = inventoryService.getProduct("P001");
        assertTrue(result.isPresent());
        assertEquals("P001", result.get().getProductId());
    }

    @Test
    @DisplayName("Test getProduct returns empty when not exists")
    void testGetProductWhenNotExists() {
        Optional<Product> result = inventoryService.getProduct("P999");
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Test getProduct returns empty for null productId")
    void testGetProductForNullId() {
        Optional<Product> result = inventoryService.getProduct(null);
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Test productExists returns false when not exists")
    void testProductExistsWhenNotExists() {
        assertFalse(inventoryService.productExists("P999"));
    }

    @Test
    @DisplayName("Test productExists returns false for null productId")
    void testProductExistsForNullId() {
        assertFalse(inventoryService.productExists(null));
    }

    @Test
    @DisplayName("Test checkStock returns true for available stock")
    void testCheckStockForAvailableStock() {
        inventoryService.addProduct(product);
        assertTrue(inventoryService.checkStock("P001", 30));
    }

    @Test
    @DisplayName("Test checkStock returns false for insufficient stock")
    void testCheckStockForInsufficientStock() {
        inventoryService.addProduct(product);
        assertFalse(inventoryService.checkStock("P001", 100));
    }

    @Test
    @DisplayName("Test checkStock returns false for non-existent product")
    void testCheckStockForNonExistentProduct() {
        assertFalse(inventoryService.checkStock("P999", 10));
    }

    @Test
    @DisplayName("Test checkStock returns false for zero quantity")
    void testCheckStockForZeroQuantity() {
        inventoryService.addProduct(product);
        assertFalse(inventoryService.checkStock("P001", 0));
    }

    @Test
    @DisplayName("Test checkStock returns false for negative quantity")
    void testCheckStockForNegativeQuantity() {
        inventoryService.addProduct(product);
        assertFalse(inventoryService.checkStock("P001", -5));
    }

    @Test
    @DisplayName("Test checkStock returns false for inactive product")
    void testCheckStockForInactiveProduct() {
        product.setActive(false);
        inventoryService.addProduct(product);
        assertFalse(inventoryService.checkStock("P001", 10));
    }

    @Test
    @DisplayName("Test reserveStock successfully")
    void testReserveStockSuccessfully() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.reserveStock("P001", 20);
        assertTrue(result);
        assertEquals(30, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test reserveStock fails for insufficient stock")
    void testReserveStockFailsForInsufficientStock() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.reserveStock("P001", 100);
        assertFalse(result);
        assertEquals(50, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test reserveStock fails for non-existent product")
    void testReserveStockFailsForNonExistentProduct() {
        boolean result = inventoryService.reserveStock("P999", 10);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test releaseStock successfully")
    void testReleaseStockSuccessfully() {
        inventoryService.addProduct(product);
        inventoryService.reserveStock("P001", 20);
        boolean result = inventoryService.releaseStock("P001", 10);
        assertTrue(result);
        assertEquals(40, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test releaseStock fails for non-existent product")
    void testReleaseStockFailsForNonExistentProduct() {
        boolean result = inventoryService.releaseStock("P999", 10);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test releaseStock fails for zero quantity")
    void testReleaseStockFailsForZeroQuantity() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.releaseStock("P001", 0);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test releaseStock fails for negative quantity")
    void testReleaseStockFailsForNegativeQuantity() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.releaseStock("P001", -5);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test isLowStock returns true when stock is low")
    void testIsLowStockWhenLow() {
        Product lowStockProduct = new Product("P002", "Mouse", new BigDecimal("500.00"), 5);
        inventoryService.addProduct(lowStockProduct);
        assertTrue(inventoryService.isLowStock("P002"));
    }

    @Test
    @DisplayName("Test isLowStock returns false when stock is sufficient")
    void testIsLowStockWhenSufficient() {
        inventoryService.addProduct(product);
        assertFalse(inventoryService.isLowStock("P001"));
    }

    @Test
    @DisplayName("Test isLowStock returns false when out of stock")
    void testIsLowStockWhenOutOfStock() {
        Product outOfStockProduct = new Product("P003", "Keyboard", new BigDecimal("1000.00"), 0);
        inventoryService.addProduct(outOfStockProduct);
        assertFalse(inventoryService.isLowStock("P003"));
    }

    @Test
    @DisplayName("Test isLowStock returns false for non-existent product")
    void testIsLowStockForNonExistentProduct() {
        assertFalse(inventoryService.isLowStock("P999"));
    }

    @Test
    @DisplayName("Test isOutOfStock returns true when stock is zero")
    void testIsOutOfStockWhenZero() {
        Product outOfStockProduct = new Product("P003", "Keyboard", new BigDecimal("1000.00"), 0);
        inventoryService.addProduct(outOfStockProduct);
        assertTrue(inventoryService.isOutOfStock("P003"));
    }

    @Test
    @DisplayName("Test isOutOfStock returns false when stock is available")
    void testIsOutOfStockWhenAvailable() {
        inventoryService.addProduct(product);
        assertFalse(inventoryService.isOutOfStock("P001"));
    }

    @Test
    @DisplayName("Test isOutOfStock returns true for non-existent product")
    void testIsOutOfStockForNonExistentProduct() {
        assertTrue(inventoryService.isOutOfStock("P999"));
    }

    @Test
    @DisplayName("Test getStockLevel returns correct level")
    void testGetStockLevel() {
        inventoryService.addProduct(product);
        assertEquals(50, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test getStockLevel returns zero for non-existent product")
    void testGetStockLevelForNonExistentProduct() {
        assertEquals(0, inventoryService.getStockLevel("P999"));
    }

    @Test
    @DisplayName("Test updateStockLevel successfully")
    void testUpdateStockLevelSuccessfully() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.updateStockLevel("P001", 100);
        assertTrue(result);
        assertEquals(100, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test updateStockLevel for 0 successfully")
    void testUpdateStockLevel0() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.updateStockLevel("P001", 0);
        assertTrue(result);
        assertEquals(0, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test updateStockLevel fails for negative quantity")
    void testUpdateStockLevelFailsForNegative() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.updateStockLevel("P001", -10);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test updateStockLevel fails for non-existent product")
    void testUpdateStockLevelFailsForNonExistentProduct() {
        boolean result = inventoryService.updateStockLevel("P999", 100);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test restockProduct successfully")
    void testRestockProductSuccessfully() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.restockProduct("P001", 25);
        assertTrue(result);
        assertEquals(75, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test restockProduct fails for zero quantity")
    void testRestockProductFailsForZero() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.restockProduct("P001", 0);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test restockProduct fails for negative quantity")
    void testRestockProductFailsForNegative() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.restockProduct("P001", -10);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test restockProduct fails for non-existent product")
    void testRestockProductFailsForNonExistentProduct() {
        boolean result = inventoryService.restockProduct("P999", 25);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test getTotalProductCount")
    void testGetTotalProductCount() {
        inventoryService.addProduct(product);
        Product product2 = new Product("P002", "Mouse", new BigDecimal("500.00"), 100);
        inventoryService.addProduct(product2);
        assertEquals(2, inventoryService.getTotalProductCount());
    }

    @Test
    @DisplayName("Test getTotalInventoryValue")
    void testGetTotalInventoryValue() {
        inventoryService.addProduct(product);
        Product product2 = new Product("P002", "Mouse", new BigDecimal("500.00"), 100);
        inventoryService.addProduct(product2);
        
        double expectedValue = (75000.00 * 50) + (500.00 * 100);
        assertEquals(expectedValue, inventoryService.getTotalInventoryValue(), 0.01);
    }

    @Test
    @DisplayName("Test deactivateProduct successfully")
    void testDeactivateProduct() {
        inventoryService.addProduct(product);
        boolean result = inventoryService.deactivateProduct("P001");
        assertTrue(result);
        assertFalse(inventoryService.getProduct("P001").get().isActive());
    }

    @Test
    @DisplayName("Test deactivateProduct fails for non-existent product")
    void testDeactivateProductFailsForNonExistent() {
        boolean result = inventoryService.deactivateProduct("P999");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test activateProduct successfully")
    void testActivateProduct() {
        inventoryService.addProduct(product);
        product.setActive(false);
        boolean result = inventoryService.activateProduct("P001");
        assertTrue(result);
        assertTrue(inventoryService.getProduct("P001").get().isActive());
    }

    @Test
    @DisplayName("Test activateProduct fails for non-existent product")
    void testActivateProductFailsForNonExistent() {
        boolean result = inventoryService.activateProduct("P999");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test clearInventory")
    void testClearInventory() {
        inventoryService.addProduct(product);
        inventoryService.clearInventory();
        assertEquals(0, inventoryService.getTotalProductCount());
    }

    @Test
    @DisplayName("Test low stock threshold boundary")
    void testLowStockThresholdBoundary() {
        InventoryService customService = new InventoryService(15);
        Product boundaryProduct = new Product("P010", "Item", new BigDecimal("100.00"), 15);
        customService.addProduct(boundaryProduct);
        assertTrue(customService.isLowStock("P010"));
    }

    @Test
    @DisplayName("Test default constructor initializes with default threshold")
    void testDefaultConstructor() {
        InventoryService defaultService = new InventoryService();
        Product testProduct = new Product("P011", "Item", new BigDecimal("100.00"), 10);
        defaultService.addProduct(testProduct);
        assertTrue(defaultService.isLowStock("P011"));
        assertEquals(0, defaultService.getTotalProductCount() - 1);
    }
}
