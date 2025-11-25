package com.ecommerce.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Order Unit Tests")
class OrderTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("ORD001", "C001");
    }

    @Test
    @DisplayName("Test order creation")
    void testOrderCreation() {
        assertEquals("ORD001", order.getOrderId());
        assertEquals("C001", order.getCustomerId());
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
        assertFalse(order.isPaid());
        assertTrue(order.isEmpty());
    }

    @Test
    @DisplayName("Test addItem adds item successfully")
    void testAddItem() {
        order.addItem("P001", 2);
        assertEquals(2, order.getItemQuantity("P001"));
        assertFalse(order.isEmpty());
    }

    @Test
    @DisplayName("Test addItem accumulates quantity for same product")
    void testAddItemAccumulates() {
        order.addItem("P001", 2);
        order.addItem("P001", 3);
        assertEquals(5, order.getItemQuantity("P001"));
    }

    @Test
    @DisplayName("Test addItem throws exception for zero quantity")
    void testAddItemThrowsExceptionForZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () -> order.addItem("P001", 0));
    }

    @Test
    @DisplayName("Test addItem throws exception for negative quantity")
    void testAddItemThrowsExceptionForNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () -> order.addItem("P001", -5));
    }

    @Test
    @DisplayName("Test addItem throws exception after order confirmed")
    void testAddItemThrowsExceptionAfterConfirmed() {
        order.addItem("P001", 2);
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        order.confirm();
        
        assertThrows(IllegalStateException.class, () -> order.addItem("P002", 1));
    }

    @Test
    @DisplayName("Test removeItem removes item successfully")
    void testRemoveItem() {
        order.addItem("P001", 2);
        boolean result = order.removeItem("P001");
        assertTrue(result);
        assertEquals(0, order.getItemQuantity("P001"));
        assertTrue(order.isEmpty());
    }

    @Test
    @DisplayName("Test removeItem returns false for non-existent item")
    void testRemoveItemForNonExistentItem() {
        boolean result = order.removeItem("P999");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test removeItem throws exception after order confirmed")
    void testRemoveItemThrowsExceptionAfterConfirmed() {
        order.addItem("P001", 2);
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        order.confirm();
        
        assertThrows(IllegalStateException.class, () -> order.removeItem("P001"));
    }

    @Test
    @DisplayName("Test getItemQuantity returns zero for non-existent item")
    void testGetItemQuantityForNonExistentItem() {
        assertEquals(0, order.getItemQuantity("P999"));
    }

    @Test
    @DisplayName("Test getTotalItemCount")
    void testGetTotalItemCount() {
        order.addItem("P001", 2);
        order.addItem("P002", 3);
        order.addItem("P003", 1);
        assertEquals(6, order.getTotalItemCount());
    }

    @Test
    @DisplayName("Test isEmpty returns false after adding items")
    void testIsEmptyAfterAddingItems() {
        order.addItem("P001", 1);
        assertFalse(order.isEmpty());
    }

    @Test
    @DisplayName("Test canBeCancelled for PENDING order")
    void testCanBeCancelledForPendingOrder() {
        assertTrue(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeCancelled for CONFIRMED order")
    void testCanBeCancelledForConfirmedOrder() {
        order.addItem("P001", 1);
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        order.confirm();
        assertTrue(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeCancelled for PROCESSING order")
    void testCanBeCancelledForProcessingOrder() {
        order.setStatus(Order.OrderStatus.PROCESSING);
        assertTrue(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeCancelled for SHIPPED order")
    void testCanBeCancelledForShippedOrder() {
        order.setStatus(Order.OrderStatus.SHIPPED);
        assertFalse(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeCancelled for DELIVERED order")
    void testCanBeCancelledForDeliveredOrder() {
        order.setStatus(Order.OrderStatus.DELIVERED);
        assertFalse(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeCancelled for CANCELLED order")
    void testCanBeCancelledForCancelledOrder() {
        order.setStatus(Order.OrderStatus.CANCELLED);
        assertFalse(order.canBeCancelled());
    }

    @Test
    @DisplayName("Test canBeRefunded for DELIVERED and paid order")
    void testCanBeRefundedForDeliveredAndPaid() {
        order.setStatus(Order.OrderStatus.DELIVERED);
        order.setPaid(true);
        assertTrue(order.canBeRefunded());
    }

    @Test
    @DisplayName("Test canBeRefunded for SHIPPED and paid order")
    void testCanBeRefundedForShippedAndPaid() {
        order.setStatus(Order.OrderStatus.SHIPPED);
        order.setPaid(true);
        assertTrue(order.canBeRefunded());
    }

    @Test
    @DisplayName("Test canBeRefunded for DELIVERED but unpaid order")
    void testCanBeRefundedForDeliveredButUnpaid() {
        order.setStatus(Order.OrderStatus.DELIVERED);
        order.setPaid(false);
        assertFalse(order.canBeRefunded());
    }

    @Test
    @DisplayName("Test canBeRefunded for PENDING order")
    void testCanBeRefundedForPendingOrder() {
        order.setPaid(true);
        assertFalse(order.canBeRefunded());
    }

    @Test
    @DisplayName("Test confirm order successfully")
    void testConfirmOrder() {
        order.addItem("P001", 2);
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        order.confirm();
        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    @DisplayName("Test confirm throws exception for non-PENDING order")
    void testConfirmThrowsExceptionForNonPendingOrder() {
        order.setStatus(Order.OrderStatus.CONFIRMED);
        assertThrows(IllegalStateException.class, () -> order.confirm());
    }

    @Test
    @DisplayName("Test confirm throws exception for empty order")
    void testConfirmThrowsExceptionForEmptyOrder() {
        assertThrows(IllegalStateException.class, () -> order.confirm());
    }

    @Test
    @DisplayName("Test cancel order successfully")
    void testCancelOrder() {
        order.cancel();
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    @DisplayName("Test cancel throws exception when not cancellable")
    void testCancelThrowsExceptionWhenNotCancellable() {
        order.setStatus(Order.OrderStatus.DELIVERED);
        assertThrows(IllegalStateException.class, () -> order.cancel());
    }

    @Test
    @DisplayName("Test calculateTotal with no discount or shipping")
    void testCalculateTotalWithNoDiscountOrShipping() {
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        assertEquals(new BigDecimal("1000.00"), order.getTotalAmount());
    }

    @Test
    @DisplayName("Test calculateTotal with discount")
    void testCalculateTotalWithDiscount() {
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(new BigDecimal("100.00"));
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        assertEquals(new BigDecimal("900.00"), order.getTotalAmount());
    }

    @Test
    @DisplayName("Test calculateTotal with shipping")
    void testCalculateTotalWithShipping() {
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(new BigDecimal("50.00"));
        order.calculateTotal();
        assertEquals(new BigDecimal("1050.00"), order.getTotalAmount());
    }

    @Test
    @DisplayName("Test calculateTotal with discount and shipping")
    void testCalculateTotalWithDiscountAndShipping() {
        order.setSubtotal(new BigDecimal("1000.00"));
        order.setDiscount(new BigDecimal("100.00"));
        order.setShippingCost(new BigDecimal("50.00"));
        order.calculateTotal();
        assertEquals(new BigDecimal("950.00"), order.getTotalAmount());
    }

    @Test
    @DisplayName("Test calculateTotal floors negative total to zero")
    void testCalculateTotalFloorsNegativeToZero() {
        order.setSubtotal(new BigDecimal("100.00"));
        order.setDiscount(new BigDecimal("200.00"));
        order.setShippingCost(BigDecimal.ZERO);
        order.calculateTotal();
        assertEquals(BigDecimal.ZERO, order.getTotalAmount());
    }

    @Test
    @DisplayName("Test order equality based on orderId")
    void testOrderEquality() {
        Order order1 = new Order("ORD001", "C001");
        Order order2 = new Order("ORD001", "C002");
        assertEquals(order1, order2);
    }

    @Test
    @DisplayName("Test order inequality")
    void testOrderInequality() {
        Order order1 = new Order("ORD001", "C001");
        Order order2 = new Order("ORD002", "C001");
        assertNotEquals(order1, order2);
    }

    @Test
    @DisplayName("Test order toString")
    void testOrderToString() {
        String toString = order.toString();
        assertTrue(toString.contains("ORD001"));
        assertTrue(toString.contains("C001"));
    }

    @Test
    @DisplayName("Test getItems returns map reference")
    void testGetItemsReturnsMapReference() {
        order.addItem("P001", 2);
        Map<String, Integer> items = order.getItems();
        assertNotNull(items);
        assertEquals(1, items.size());
    }

    @Test
    @DisplayName("Test default constructor initializes order")
    void testDefaultConstructor() {
        Order emptyOrder = new Order();
        assertNull(emptyOrder.getOrderId());
        assertNull(emptyOrder.getCustomerId());
        assertEquals(Order.OrderStatus.PENDING, emptyOrder.getStatus());
        assertFalse(emptyOrder.isPaid());
        assertTrue(emptyOrder.isEmpty());
    }

    @Test
    @DisplayName("Test order hashCode consistency")
    void testOrderHashCode() {
        Order order1 = new Order("ORD001", "C001");
        Order order2 = new Order("ORD001", "C002");
        assertEquals(order1.hashCode(), order2.hashCode());
    }
}
