package com.ecommerce.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

//Service for managing orders.
//Integrates with InventoryService and PaymentService.
public class OrderService {
    private Map<String, Order> orders;
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private int orderCounter;

    public OrderService(InventoryService inventoryService, PaymentService paymentService) {
        this.orders = new HashMap<>();
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.orderCounter = 1;
    }

    //Creates a new order for a customer.
    public Order createOrder(String customerId) {
        if (customerId == null || customerId.isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }
        
        String orderId = generateOrderId();
        Order order = new Order(orderId, customerId);
        orders.put(orderId, order);
        return order;
    }

    //Adds an item to an order.
    public boolean addItemToOrder(String orderId, String productId, int quantity) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        Order order = orderOpt.get();
        
        // Check if product exists and has stock
        if (!inventoryService.checkStock(productId, quantity)) {
            return false;
        }
        
        try {
            order.addItem(productId, quantity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //Removes an item from an order.
    public boolean removeItemFromOrder(String orderId, String productId) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        return orderOpt.get().removeItem(productId);
    }

    //Calculates the order totals including discount and shipping.
    public void calculateOrderTotals(String orderId, Customer customer) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            throw new IllegalArgumentException("Order not found");
        }
        
        Order order = orderOpt.get();
        
        // Calculate subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalShipping = BigDecimal.ZERO;
        
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();
            
            Optional<Product> productOpt = inventoryService.getProduct(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(quantity));
                subtotal = subtotal.add(itemTotal);
                
                // Calculate shipping per product
                BigDecimal productShipping = product.calculateShippingCost().multiply(new BigDecimal(quantity));
                totalShipping = totalShipping.add(productShipping);
            }
        }
        
        order.setSubtotal(subtotal);
        
        // Calculate discount
        BigDecimal discount = calculateDiscount(subtotal, customer);
        order.setDiscount(discount);
        
        // Calculate shipping (free for eligible customers)
        BigDecimal shippingCost = customer.isEligibleForFreeShipping() ? 
                                  BigDecimal.ZERO : totalShipping;
        order.setShippingCost(shippingCost);
        
        // Calculate total
        order.calculateTotal();
    }

    //Calculates discount based on customer type and order amount.
    private BigDecimal calculateDiscount(BigDecimal amount, Customer customer) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Get customer type discount
        double discountPercentage = customer.getDiscountPercentage();
        
        // Additional discount for bulk orders
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            discountPercentage += 5.0; // Extra 5% for orders > 10000
        } else if (amount.compareTo(new BigDecimal("5000")) > 0) {
            discountPercentage += 3.0; // Extra 3% for orders > 5000
        }
        
        // Cap maximum discount at 25%
        if (discountPercentage > 25.0) {
            discountPercentage = 25.0;
        }
        
        return amount.multiply(BigDecimal.valueOf(discountPercentage)).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    //Places an order (confirms and reserves inventory).
    public boolean placeOrder(String orderId, Customer customer, String shippingAddress, 
                             Order.PaymentMethod paymentMethod) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        Order order = orderOpt.get();
        
        if (order.isEmpty()) {
            return false;
        }
        
        // Calculate totals
        calculateOrderTotals(orderId, customer);
        
        // Reserve inventory
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();
            
            if (!inventoryService.reserveStock(productId, quantity)) {
                // Rollback previously reserved stock
                rollbackStockReservation(order, productId);
                return false;
            }
        }
        
        // Set order details
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        
        try {
            order.confirm();
            
            // Process payment
            boolean paymentSuccess = paymentService.processPayment(order, customer);
            
            if (paymentSuccess) {
                order.setStatus(Order.OrderStatus.PROCESSING);
                return true;
            } else {
                // Rollback stock reservation if payment fails
                rollbackStockReservation(order, null);
                order.setStatus(Order.OrderStatus.PENDING);
                return false;
            }
        } catch (Exception e) {
            rollbackStockReservation(order, null);
            return false;
        }
    }

    //Rollback stock reservation for failed orders.
    private void rollbackStockReservation(Order order, String stopAtProductId) {
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            String productId = entry.getKey();
            
            if (productId.equals(stopAtProductId)) {
                break;
            }
            
            int quantity = entry.getValue();
            inventoryService.releaseStock(productId, quantity);
        }
    }

    //Cancels an order.
    public boolean cancelOrder(String orderId) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        Order order = orderOpt.get();
        
        if (!order.canBeCancelled()) {
            return false;
        }
        
        // Release reserved inventory
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            inventoryService.releaseStock(entry.getKey(), entry.getValue());
        }
        
        // Process refund if paid
        if (order.isPaid()) {
            paymentService.processRefund(order);
        }
        
        order.cancel();
        return true;
    }

    //Processes a refund for an order.
    public boolean refundOrder(String orderId) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        Order order = orderOpt.get();
        
        if (!order.canBeRefunded()) {
            return false;
        }
        
        boolean refundSuccess = paymentService.processRefund(order);
        
        if (refundSuccess) {
            // Return items to inventory
            for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
                inventoryService.releaseStock(entry.getKey(), entry.getValue());
            }
        }
        
        return refundSuccess;
    }

    //Updates order status.
    public boolean updateOrderStatus(String orderId, Order.OrderStatus newStatus) {
        Optional<Order> orderOpt = getOrder(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        
        Order order = orderOpt.get();
        
        // Validate status transition
        if (!isValidStatusTransition(order.getStatus(), newStatus)) {
            return false;
        }
        
        order.setStatus(newStatus);
        return true;
    }

    //Validates status transitions.
    private boolean isValidStatusTransition(Order.OrderStatus currentStatus, 
                                           Order.OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            return false;
        }
        
        switch (currentStatus) {
            case PENDING:
                return newStatus == Order.OrderStatus.CONFIRMED || 
                       newStatus == Order.OrderStatus.CANCELLED;
            case CONFIRMED:
                return newStatus == Order.OrderStatus.PROCESSING || 
                       newStatus == Order.OrderStatus.CANCELLED;
            case PROCESSING:
                return newStatus == Order.OrderStatus.SHIPPED || 
                       newStatus == Order.OrderStatus.CANCELLED;
            case SHIPPED:
                return newStatus == Order.OrderStatus.DELIVERED || 
                       newStatus == Order.OrderStatus.REFUNDED;
            case DELIVERED:
                return newStatus == Order.OrderStatus.REFUNDED;
            case CANCELLED:
            case REFUNDED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    //Gets an order by ID.
    public Optional<Order> getOrder(String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(orders.get(orderId));
    }

    //Gets all orders for a customer.
    public List<Order> getCustomerOrders(String customerId) {
        List<Order> customerOrders = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getCustomerId().equals(customerId)) {
                customerOrders.add(order);
            }
        }
        return customerOrders;
    }

    //Gets orders by status.
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        List<Order> statusOrders = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getStatus() == status) {
                statusOrders.add(order);
            }
        }
        return statusOrders;
    }

    //Generates a unique order ID.
    private String generateOrderId() {
        return String.format("ORD%06d", orderCounter++);
    }

    //Gets total number of orders.
    public int getTotalOrderCount() {
        return orders.size();
    }

    //Clears all orders (for testing).
    public void clearOrders() {
        orders.clear();
        orderCounter = 1;
    }
}
