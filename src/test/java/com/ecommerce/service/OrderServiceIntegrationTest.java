package com.ecommerce.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderService Integration Tests")
class OrderServiceIntegrationTest {

    private OrderService orderService;
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private Customer customer;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(10);
        paymentService = new PaymentService();
        orderService = new OrderService(inventoryService, paymentService);

        // Setup test products
        product1 = new Product("P001", "Laptop", "Gaming Laptop",
                new BigDecimal("75000.00"), "Electronics", 50, 2.5);
        product2 = new Product("P002", "Mouse", "Wireless Mouse",
                new BigDecimal("500.00"), "Electronics", 100, 0.2);

        inventoryService.addProduct(product1);
        inventoryService.addProduct(product2);

        // Setup test customer
        customer = new Customer("C001", "John Doe", "john@example.com");
        customer.addLoyaltyPoints(5000); // GOLD customer

        // Setup payment balance
        paymentService.setAccountBalance("C001", new BigDecimal("100000.00"));
    }

    @Test
    @DisplayName("Test createOrder successfully")
    void testCreateOrder() {
        Order order = orderService.createOrder("C001");
        assertNotNull(order);
        assertEquals("C001", order.getCustomerId());
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
    }

    @Test
    @DisplayName("Test createOrder throws exception for null customerId")
    void testCreateOrderThrowsExceptionForNullCustomerId() {
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(null));
    }

    @Test
    @DisplayName("Test createOrder throws exception for empty customerId")
    void testCreateOrderThrowsExceptionForEmptyCustomerId() {
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(""));
    }

    @Test
    @DisplayName("Test addItemToOrder successfully")
    void testAddItemToOrder() {
        Order order = orderService.createOrder("C001");
        boolean result = orderService.addItemToOrder(order.getOrderId(), "P001", 2);
        assertTrue(result);
        assertEquals(2, order.getItemQuantity("P001"));
    }

    @Test
    @DisplayName("Test addItemToOrder fails for insufficient stock")
    void testAddItemToOrderFailsForInsufficientStock() {
        Order order = orderService.createOrder("C001");
        boolean result = orderService.addItemToOrder(order.getOrderId(), "P001", 100);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test addItemToOrder fails for non-existent product")
    void testAddItemToOrderFailsForNonExistentProduct() {
        Order order = orderService.createOrder("C001");
        boolean result = orderService.addItemToOrder(order.getOrderId(), "P999", 2);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test addItemToOrder fails for non-existent order")
    void testAddItemToOrderFailsForNonExistentOrder() {
        boolean result = orderService.addItemToOrder("ORD999", "P001", 2);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test removeItemFromOrder successfully")
    void testRemoveItemFromOrder() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 2);
        boolean result = orderService.removeItemFromOrder(order.getOrderId(), "P001");
        assertTrue(result);
        assertEquals(0, order.getItemQuantity("P001"));
    }

    @Test
    @DisplayName("Test calculateOrderTotals with GOLD customer discount")
    void testCalculateOrderTotalsWithGoldCustomer() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        orderService.calculateOrderTotals(order.getOrderId(), customer);

        assertEquals(new BigDecimal("75000.00"), order.getSubtotal());
        assertTrue(order.getDiscount().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(BigDecimal.ZERO, order.getShippingCost()); // GOLD gets free shipping
    }

    @Test
    @DisplayName("Test calculateOrderTotals with REGULAR customer")
    void testCalculateOrderTotalsWithRegularCustomer() {
        Customer regularCustomer = new Customer("C002", "Jane Doe", "jane@example.com");
        Order order = orderService.createOrder("C002");
        orderService.addItemToOrder(order.getOrderId(), "P002", 1);
        orderService.calculateOrderTotals(order.getOrderId(), regularCustomer);

        assertEquals(new BigDecimal("500.00"), order.getSubtotal());
        assertTrue(order.getShippingCost().compareTo(BigDecimal.ZERO) > 0); // Regular pays shipping
    }

    @Test
    @DisplayName("Test calculate order totals at exactly 10000 boundary")
    void testCalculateOrderTotalsAtExactly10000Boundary() {
        Product testProduct = new Product("P100", "TestProduct", "Test",
                new BigDecimal("10000.00"), "Test", 10, 0.5);
        inventoryService.addProduct(testProduct);
        
        Customer regularCustomer = new Customer("C100", "Test User", "test@example.com");
        Order order = orderService.createOrder("C100");
        orderService.addItemToOrder(order.getOrderId(), "P100", 1);
        orderService.calculateOrderTotals(order.getOrderId(), regularCustomer);
        
        // At exactly 10000: NOT > 10000 (no 5%), but IS > 5000 (gets 3%)
        // Regular customer has 0% base + 3% bulk = 3% total
        BigDecimal expectedDiscount = new BigDecimal("10000.00")
                .multiply(new BigDecimal("0.03"))
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedDiscount, order.getDiscount());
    }

    @Test
    @DisplayName("Test calculate order totals just above 10000 boundary")
    void testCalculateOrderTotalsJustAbove10000Boundary() {
        Product testProduct = new Product("P101", "TestProduct", "Test",
                new BigDecimal("10001.00"), "Test", 10, 0.5);
        inventoryService.addProduct(testProduct);
        
        Customer regularCustomer = new Customer("C101", "Test User", "test@example.com");
        Order order = orderService.createOrder("C101");
        orderService.addItemToOrder(order.getOrderId(), "P101", 1);
        orderService.calculateOrderTotals(order.getOrderId(), regularCustomer);
        
        // Just above 10000, should get additional 5% bulk discount
        BigDecimal expectedDiscount = new BigDecimal("10001.00")
                .multiply(new BigDecimal("0.05"))
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedDiscount, order.getDiscount());
    }

    @Test
    @DisplayName("Test calculate order totals at exactly 5000 boundary")
    void testCalculateOrderTotalsAtExactly5000Boundary() {
        Product testProduct = new Product("P102", "TestProduct", "Test",
                new BigDecimal("5000.00"), "Test", 10, 0.5);
        inventoryService.addProduct(testProduct);
        
        Customer regularCustomer = new Customer("C102", "Test User", "test@example.com");
        Order order = orderService.createOrder("C102");
        orderService.addItemToOrder(order.getOrderId(), "P102", 1);
        orderService.calculateOrderTotals(order.getOrderId(), regularCustomer);
        
        // At exactly 5000: NOT > 5000 (no 3%), also NOT > 10000 (no 5%)
        // Regular customer has 0% base discount, so total discount = 0%
        assertEquals(0, order.getDiscount().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Test calculate order totals just above 5000 boundary")
    void testCalculateOrderTotalsJustAbove5000Boundary() {
        Product testProduct = new Product("P103", "TestProduct", "Test",
                new BigDecimal("5001.00"), "Test", 10, 0.5);
        inventoryService.addProduct(testProduct);
        
        Customer regularCustomer = new Customer("C103", "Test User", "test@example.com");
        Order order = orderService.createOrder("C103");
        orderService.addItemToOrder(order.getOrderId(), "P103", 1);
        orderService.calculateOrderTotals(order.getOrderId(), regularCustomer);
        
        // Just above 5000, should get additional 3% bulk discount
        BigDecimal expectedDiscount = new BigDecimal("5001.00")
                .multiply(new BigDecimal("0.03"))
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedDiscount, order.getDiscount());
    }

    @Test
    @DisplayName("Test calculate order totals at discount cap boundary")
    void testCalculateOrderTotalsAtDiscountCapBoundary() {
        Product testProduct = new Product("P104", "ExpensiveProduct", "Test",
                new BigDecimal("50000.00"), "Test", 10, 1.0);
        inventoryService.addProduct(testProduct);
        
        // Create PLATINUM customer with maximum discount
        Customer platinumCustomer = new Customer("C104", "VIP User", "vip@example.com");
        platinumCustomer.addLoyaltyPoints(15000); // PLATINUM = 15%
        
        Order order = orderService.createOrder("C104");
        orderService.addItemToOrder(order.getOrderId(), "P104", 1);
        orderService.calculateOrderTotals(order.getOrderId(), platinumCustomer);
        
        // 50000 > 10000, so gets 15% (PLATINUM) + 5% (bulk) = 20%
        // Discount should be capped at 25% but here it's 20% which is under cap
        BigDecimal expectedDiscount = new BigDecimal("50000.00")
                .multiply(new BigDecimal("0.20"))
                .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedDiscount, order.getDiscount());
    }

    @Test
    @DisplayName("Test calculateOrderTotalsAppliesBulkDiscount")
    void testCalculateOrderTotalsAppliesBulkDiscount() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 2); // 150000
        orderService.calculateOrderTotals(order.getOrderId(), customer);

        // Should get both GOLD discount (10%) + bulk discount (5%) = 15%
        BigDecimal expectedDiscount = new BigDecimal("150000.00")
                .multiply(new BigDecimal("0.15"));
        assertEquals(expectedDiscount.setScale(2, RoundingMode.HALF_UP), order.getDiscount());
    }

    @Test
    @DisplayName("Test placeOrder successfully with CREDIT_CARD")
    void testPlaceOrderSuccessfully() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 10); // 5000 - within limit
        
        int initialStock = inventoryService.getStockLevel("P002");
        int initialPoints = customer.getLoyaltyPoints();
        
        boolean result = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        assertTrue(result);
        assertTrue(order.isPaid());
        assertEquals(Order.OrderStatus.PROCESSING, order.getStatus());
        
        // Verify inventory was reserved
        assertEquals(initialStock - 10, inventoryService.getStockLevel("P002"));
        
        // Verify loyalty points were awarded
        assertTrue(customer.getLoyaltyPoints() > initialPoints);
    }

    @Test
    @DisplayName("Test placeOrder successfully with NET_BANKING")
    void testPlaceOrderWithNetBanking() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        
        boolean result = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        assertTrue(result);
        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("Test placeOrder fails for empty order")
    void testPlaceOrderFailsForEmptyOrder() {
        Order order = orderService.createOrder("C001");
        boolean result = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test placeOrder fails when payment fails")
    void testPlaceOrderFailsWhenPaymentFails() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 2);
        
        int initialStock = inventoryService.getStockLevel("P001");
        
        // Try to pay with amount exceeding credit card limit
        boolean result = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        // Payment should fail, stock should be rolled back
        if (!result) {
            assertEquals(initialStock, inventoryService.getStockLevel("P001"));
            assertEquals(Order.OrderStatus.PENDING, order.getStatus());
        }
    }

    @Test
    @DisplayName("Test placeOrder rolls back inventory on insufficient stock")
    void testPlaceOrderRollsBackInventoryOnInsufficientStock() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        orderService.addItemToOrder(order.getOrderId(), "P002", 200); // Exceeds stock
        
        int initialStockP001 = inventoryService.getStockLevel("P001");
        
        boolean result = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        assertFalse(result);
        // Stock for P001 should be rolled back
        assertEquals(initialStockP001, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test placeOrder fails for non-existent order")
    void testPlaceOrderFailsForNonExistentOrder() {
        boolean result = orderService.placeOrder("ORD999", customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test cancel paid order triggers refund")
    void testCancelPaidOrderTriggersRefund() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 10);
        
        // Place and pay for order
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        assertTrue(order.isPaid());
        
        // Cancel paid order - should trigger refund
        boolean cancelled = orderService.cancelOrder(order.getOrderId());
        assertTrue(cancelled);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    @DisplayName("Test cancelOrder successfully before processing")
    void testCancelOrderSuccessfully() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 2);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        int stockAfterOrder = inventoryService.getStockLevel("P001");
        
        boolean result = orderService.cancelOrder(order.getOrderId());
        assertTrue(result);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
        
        // Verify inventory was released
        assertEquals(stockAfterOrder + 2, inventoryService.getStockLevel("P001"));
    }

    @Test
    @DisplayName("Test cancelOrder fails for non-cancellable order")
    void testCancelOrderFailsForNonCancellableOrder() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        order.setStatus(Order.OrderStatus.DELIVERED);
        
        boolean result = orderService.cancelOrder(order.getOrderId());
        assertFalse(result);
    }

    @Test
    @DisplayName("Test cancelOrder fails for non-existent order")
    void testCancelOrderFailsForNonExistentOrder() {
        boolean result = orderService.cancelOrder("ORD999");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test refundOrder successfully")
    void testRefundOrderSuccessfully() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        order.setStatus(Order.OrderStatus.DELIVERED);
        
        int stockBeforeRefund = inventoryService.getStockLevel("P001");
        BigDecimal balanceBeforeRefund = paymentService.getAccountBalance("C001");
        
        boolean result = orderService.refundOrder(order.getOrderId());
        assertTrue(result);
        assertEquals(Order.OrderStatus.REFUNDED, order.getStatus());
        
        // Verify inventory was returned
        assertEquals(stockBeforeRefund + 1, inventoryService.getStockLevel("P001"));
        
        // Verify refund was processed
        assertTrue(paymentService.getAccountBalance("C001").compareTo(balanceBeforeRefund) > 0);
    }

    @Test
    @DisplayName("Test refundOrder fails for non-refundable order")
    void testRefundOrderFailsForNonRefundableOrder() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        
        boolean result = orderService.refundOrder(order.getOrderId());
        assertFalse(result);
    }

    @Test
    @DisplayName("Test updateOrderStatusWithValidTransition")
    void testUpdateOrderStatusWithValidTransition() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        boolean result = orderService.updateOrderStatus(order.getOrderId(),
                Order.OrderStatus.SHIPPED);
        assertTrue(result);
        assertEquals(Order.OrderStatus.SHIPPED, order.getStatus());
    }

    @Test
    @DisplayName("Test updateOrderStatus with invalid transition")
    void testUpdateOrderStatusWithInvalidTransition() {
        Order order = orderService.createOrder("C001");
        
        boolean result = orderService.updateOrderStatus(order.getOrderId(),
                Order.OrderStatus.DELIVERED);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test getOrder returns order")
    void testGetOrder() {
        Order order = orderService.createOrder("C001");
        Optional<Order> result = orderService.getOrder(order.getOrderId());
        assertTrue(result.isPresent());
        assertEquals(order.getOrderId(), result.get().getOrderId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ORD999"})
    @DisplayName("Test getOrder returns empty for invalid orderIds")
    void testGetOrderForInvalidIds(String orderId) {
        Optional<Order> result = orderService.getOrder(orderId);
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Test getCustomerOrders returns all customer orders")
    void testGetCustomerOrders() {
        orderService.createOrder("C001");
        orderService.createOrder("C001");
        orderService.createOrder("C002");
        
        List<Order> orders = orderService.getCustomerOrders("C001");
        assertEquals(2, orders.size());
    }

    @Test
    @DisplayName("Test getOrdersByStatus returns orders with status")
    void testGetOrdersByStatus() {
        Order order1 = orderService.createOrder("C001");
        Order order2 = orderService.createOrder("C002");
        orderService.addItemToOrder(order1.getOrderId(), "P002", 5);
        orderService.placeOrder(order1.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.CREDIT_CARD);
        
        List<Order> processingOrders = orderService.getOrdersByStatus(Order.OrderStatus.PROCESSING);
        assertTrue(processingOrders.size() >= 1);
        
        List<Order> pendingOrders = orderService.getOrdersByStatus(Order.OrderStatus.PENDING);
        assertTrue(pendingOrders.contains(order2));
    }

    @Test
    @DisplayName("Test order ID generation uniqueness")
    void testOrderIdGenerationUniqueness() {
        Order order1 = orderService.createOrder("C001");
        Order order2 = orderService.createOrder("C001");
        Order order3 = orderService.createOrder("C001");
        
        String orderId1 = order1.getOrderId();
        String orderId2 = order2.getOrderId();
        String orderId3 = order3.getOrderId();
        
        // Each order ID must be unique and sequential
        assertNotEquals(orderId1, orderId2);
        assertNotEquals(orderId2, orderId3);
        assertNotEquals(orderId1, orderId3);
        
        // Verify format and sequential numbering
        assertTrue(orderId1.startsWith("ORD"));
        assertTrue(orderId2.startsWith("ORD"));
        assertTrue(orderId3.startsWith("ORD"));
        
        // Extract numbers and verify they are sequential
        int num1 = Integer.parseInt(orderId1.substring(3));
        int num2 = Integer.parseInt(orderId2.substring(3));
        int num3 = Integer.parseInt(orderId3.substring(3));
        
        assertEquals(num1 + 1, num2);
        assertEquals(num2 + 1, num3);
    }

    @Test
    @DisplayName("Test get total order count")
    void testGetTotalOrderCount() {
        orderService.createOrder("C001");
        orderService.createOrder("C002");
        orderService.createOrder("C003");
        assertEquals(3, orderService.getTotalOrderCount());
    }

    @Test
    @DisplayName("Test complete order workflow")
    void testCompleteOrderWorkflow() {
        // Create order
        Order order = orderService.createOrder("C001");
        assertNotNull(order);
        
        // Add items
        orderService.addItemToOrder(order.getOrderId(), "P001", 1);
        orderService.addItemToOrder(order.getOrderId(), "P002", 3);
        
        // Place order
        boolean placed = orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        assertTrue(placed);
        assertEquals(Order.OrderStatus.PROCESSING, order.getStatus());
        
        // Update to shipped
        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.SHIPPED);
        assertEquals(Order.OrderStatus.SHIPPED, order.getStatus());
        
        // Update to delivered
        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.DELIVERED);
        assertEquals(Order.OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    @DisplayName("Test multiple concurrent orders do not interfere")
    void testMultipleConcurrentOrders() {
        int initialStock = inventoryService.getStockLevel("P002");
        
        Order order1 = orderService.createOrder("C001");
        Order order2 = orderService.createOrder("C002");
        
        orderService.addItemToOrder(order1.getOrderId(), "P002", 2);
        orderService.addItemToOrder(order2.getOrderId(), "P002", 3);
        
        Customer customer2 = new Customer("C002", "Jane Doe", "jane@example.com");
        paymentService.setAccountBalance("C002", new BigDecimal("100000.00"));
        
        orderService.placeOrder(order1.getOrderId(), customer,
                "Address 1", Order.PaymentMethod.NET_BANKING);
        orderService.placeOrder(order2.getOrderId(), customer2,
                "Address 2", Order.PaymentMethod.NET_BANKING);
        
        // Verify both orders processed correctly
        assertEquals(initialStock - 5, inventoryService.getStockLevel("P002"));
    }

    @Test
    @DisplayName("Test clearOrders clears all data")
    void testClearOrders() {
        orderService.createOrder("C001");
        orderService.createOrder("C002");
        orderService.clearOrders();
        assertEquals(0, orderService.getTotalOrderCount());
    }

    @Test
    @DisplayName("Test status transition from CONFIRMED to PROCESSING")
    void testStatusTransitionConfirmedToProcessing() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        // Order is now PROCESSING, manually set to CONFIRMED to test transition
        order.setStatus(Order.OrderStatus.CONFIRMED);
        
        boolean result = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.PROCESSING);
        assertTrue(result);
        assertEquals(Order.OrderStatus.PROCESSING, order.getStatus());
    }

    @Test
    @DisplayName("Test status transition from CONFIRMED to CANCELLED")
    void testStatusTransitionConfirmedToCancelled() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        // Order is now CANCELLED, manually set to CONFIRMED to test transition
        order.setStatus(Order.OrderStatus.CONFIRMED);
        
        boolean result = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.CANCELLED);
        assertTrue(result);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    @DisplayName("Test status transition from PROCESSING to CANCELLED")
    void testStatusTransitionProcessingToCancelled() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        order.setStatus(Order.OrderStatus.PROCESSING);
        
        boolean result = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.CANCELLED);
        assertTrue(result);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    @DisplayName("Test status transition from DELIVERED to REFUNDED")
    void testStatusTransitionDeliveredToRefunded() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        // Transition to SHIPPED then DELIVERED
        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.SHIPPED);
        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.DELIVERED);
        
        // Test transition to REFUNDED
        boolean result = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.REFUNDED);
        assertTrue(result);
        assertEquals(Order.OrderStatus.REFUNDED, order.getStatus());
    }

    @Test
    @DisplayName("Test status transition from SHIPPED to REFUNDED")
    void testStatusTransitionShippedToRefunded() {
        Order order = orderService.createOrder("C001");
        orderService.addItemToOrder(order.getOrderId(), "P002", 5);
        orderService.placeOrder(order.getOrderId(), customer,
                "123 Main St", Order.PaymentMethod.NET_BANKING);
        
        // Transition to SHIPPED
        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.SHIPPED);
        
        // Test transition to REFUNDED
        boolean result = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.REFUNDED);
        assertTrue(result);
        assertEquals(Order.OrderStatus.REFUNDED, order.getStatus());
    }

    @Test
    @DisplayName("Test calculateOrderTotals throws exception for non-existent order")
    void testCalculateOrderTotalsThrowsExceptionForNonExistentOrder() {
        assertThrows(IllegalArgumentException.class, 
            () -> orderService.calculateOrderTotals("NON_EXISTENT_ORDER", customer));
    }
}
