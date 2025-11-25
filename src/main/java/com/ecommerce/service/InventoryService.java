package com.ecommerce.service;

import com.ecommerce.model.Product;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

//Service for managing product inventory.
public class InventoryService {
    private Map<String, Product> inventory;
    private int lowStockThreshold;

    public InventoryService() {
        this.inventory = new HashMap<>();
        this.lowStockThreshold = 10;
    }

    public InventoryService(int lowStockThreshold) {
        this.inventory = new HashMap<>();
        this.lowStockThreshold = lowStockThreshold;
    }

    //Adds a product to the inventory.
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (product.getProductId() == null || product.getProductId().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        inventory.put(product.getProductId(), product);
    }

    //Removes a product from the inventory.
    public boolean removeProduct(String productId) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        return inventory.remove(productId) != null;
    }

    //Gets a product by ID.
    public Optional<Product> getProduct(String productId) {
        if (productId == null || productId.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(inventory.get(productId));
    }

    //Checks if a product exists in inventory.
    public boolean productExists(String productId) {
        return productId != null && inventory.containsKey(productId);
    }

    //Checks if sufficient stock is available for a product.
    public boolean checkStock(String productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        
        Product p = product.get();
        return p.isActive() && p.hasStock(quantity);
    }

    //Reserves stock for an order.
    public boolean reserveStock(String productId, int quantity) {
        if (!checkStock(productId, quantity)) {
            return false;
        }
        
        Product product = inventory.get(productId);
        try {
            product.reduceStock(quantity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //Releases reserved stock (e.g., when order is cancelled).
    public boolean releaseStock(String productId, int quantity) {
        Optional<Product> productOpt = getProduct(productId);
        if (!productOpt.isPresent() || quantity <= 0) {
            return false;
        }
        
        try {
            productOpt.get().increaseStock(quantity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //Checks if product stock is low.
    public boolean isLowStock(String productId) {
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        return product.get().getStockQuantity() <= lowStockThreshold && 
               product.get().getStockQuantity() > 0;
    }

    //Checks if product is out of stock.
    public boolean isOutOfStock(String productId) {
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return true;
        }
        return product.get().getStockQuantity() == 0;
    }

    //Gets the current stock level for a product.
    public int getStockLevel(String productId) {
        Optional<Product> product = getProduct(productId);
        return product.map(Product::getStockQuantity).orElse(0);
    }

    //Updates the stock level for a product.
    public boolean updateStockLevel(String productId, int newQuantity) {
        if (newQuantity < 0) {
            return false;
        }
        
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        
        product.get().setStockQuantity(newQuantity);
        return true;
    }

    //Restocks a product by adding quantity.
    public boolean restockProduct(String productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        
        try {
            product.get().increaseStock(quantity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //Gets the total number of products in inventory.
    public int getTotalProductCount() {
        return inventory.size();
    }

    //Gets the total value of inventory.
    public double getTotalInventoryValue() {
        return inventory.values().stream()
                .mapToDouble(p -> p.getPrice().doubleValue() * p.getStockQuantity())
                .sum();
    }

    //Deactivates a product.
    public boolean deactivateProduct(String productId) {
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        product.get().setActive(false);
        return true;
    }

    //Activates a product.
    public boolean activateProduct(String productId) {
        Optional<Product> product = getProduct(productId);
        if (!product.isPresent()) {
            return false;
        }
        product.get().setActive(true);
        return true;
    }

    //Clears all inventory (for testing purposes).
    public void clearInventory() {
        inventory.clear();
    }
}
