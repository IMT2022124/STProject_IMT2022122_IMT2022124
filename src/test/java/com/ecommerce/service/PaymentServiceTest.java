package com.ecommerce.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PaymentService Unit Tests")
class PaymentServiceTest {

    private PaymentService paymentService;
    private Order order;
    private Customer customer;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService();
        order = new Order("ORD001", "C001");
        customer = new Customer("C001", "John Doe", "john@example.com");
        
        order.setTotalAmount(new BigDecimal("1000.00"));
        order.setPaymentMethod(Order.PaymentMethod.CREDIT_CARD);
    }

    @Test
    @DisplayName("Test processPayment successfully with CREDIT_CARD")
    void testProcessPaymentWithCreditCard() {
        boolean result = paymentService.processPayment(order, customer);
        assertTrue(result);
        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment fails for null order")
    void testProcessPaymentFailsForNullOrder() {
        boolean result = paymentService.processPayment(null, customer);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processPayment fails for null customer")
    void testProcessPaymentFailsForNullCustomer() {
        boolean result = paymentService.processPayment(order, null);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processPayment fails for zero amount")
    void testProcessPaymentFailsForZeroAmount() {
        order.setTotalAmount(BigDecimal.ZERO);
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processPayment fails for negative amount")
    void testProcessPaymentFailsForNegativeAmount() {
        order.setTotalAmount(new BigDecimal("-100.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processPayment fails if already paid")
    void testProcessPaymentFailsIfAlreadyPaid() {
        order.setPaid(true);
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processPayment with CREDIT_CARD exceeding limit")
    void testProcessPaymentWithCreditCardExceedingLimit() {
        order.setTotalAmount(new BigDecimal("15000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with DEBIT_CARD")
    void testProcessPaymentWithDebitCard() {
        order.setPaymentMethod(Order.PaymentMethod.DEBIT_CARD);
        order.setTotalAmount(new BigDecimal("10000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertTrue(result);
        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with NET_BANKING with sufficient balance")
    void testProcessPaymentWithNetBankingSufficientBalance() {
        order.setPaymentMethod(Order.PaymentMethod.NET_BANKING);
        paymentService.setAccountBalance("C001", new BigDecimal("1000.00"));
        
        boolean result = paymentService.processPayment(order, customer);
        assertTrue(result);
        assertTrue(order.isPaid());
        assertEquals(new BigDecimal("00.00"), paymentService.getAccountBalance("C001"));
    }

    @Test
    @DisplayName("Test processPayment with NET_BANKING with insufficient balance")
    void testProcessPaymentWithNetBankingInsufficientBalance() {
        order.setPaymentMethod(Order.PaymentMethod.NET_BANKING);
        paymentService.setAccountBalance("C001", new BigDecimal("500.00"));
        
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with UPI")
    void testProcessPaymentWithUPI() {
        order.setPaymentMethod(Order.PaymentMethod.UPI);
        order.setTotalAmount(new BigDecimal("50000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertTrue(result);
        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with UPI exceeding limit")
    void testProcessPaymentWithUPIExceedingLimit() {
        order.setPaymentMethod(Order.PaymentMethod.UPI);
        order.setTotalAmount(new BigDecimal("60000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with CASH_ON_DELIVERY")
    void testProcessPaymentWithCashOnDelivery() {
        order.setPaymentMethod(Order.PaymentMethod.CASH_ON_DELIVERY);
        order.setTotalAmount(new BigDecimal("5000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertTrue(result);
        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment with CASH_ON_DELIVERY exceeding limit")
    void testProcessPaymentWithCODExceedingLimit() {
        order.setPaymentMethod(Order.PaymentMethod.CASH_ON_DELIVERY);
        order.setTotalAmount(new BigDecimal("6000.00"));
        boolean result = paymentService.processPayment(order, customer);
        assertFalse(result);
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("Test processPayment awards loyalty points")
    void testProcessPaymentAwardsLoyaltyPoints() {
        int initialPoints = customer.getLoyaltyPoints();
        paymentService.processPayment(order, customer);
        assertTrue(customer.getLoyaltyPoints() > initialPoints);
    }

    @Test
    @DisplayName("Test processRefund successfully")
    void testProcessRefundSuccessfully() {
        order.setPaid(true);
        order.setStatus(Order.OrderStatus.DELIVERED);
        
        BigDecimal initialBalance = paymentService.getAccountBalance("C001");
        boolean result = paymentService.processRefund(order);
        
        assertTrue(result);
        assertFalse(order.isPaid());
        assertEquals(Order.OrderStatus.REFUNDED, order.getStatus());
        assertEquals(initialBalance.add(order.getTotalAmount()), 
                    paymentService.getAccountBalance("C001"));
    }

    @Test
    @DisplayName("Test processRefund fails for null order")
    void testProcessRefundFailsForNullOrder() {
        boolean result = paymentService.processRefund(null);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processRefund fails for unpaid order")
    void testProcessRefundFailsForUnpaidOrder() {
        order.setPaid(false);
        boolean result = paymentService.processRefund(order);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test processRefund fails when order cannot be refunded")
    void testProcessRefundFailsWhenCannotBeRefunded() {
        order.setPaid(true);
        order.setStatus(Order.OrderStatus.PENDING);
        boolean result = paymentService.processRefund(order);
        assertFalse(result);
    }

    @Test
    @DisplayName("Test calculateTransactionFee for valid amount")
    void testCalculateTransactionFeeForValidAmount() {
        BigDecimal fee = paymentService.calculateTransactionFee(new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("25.00"), fee);
    }

    @Test
    @DisplayName("Test calculateTransactionFee for zero amount")
    void testCalculateTransactionFeeForZeroAmount() {
        BigDecimal fee = paymentService.calculateTransactionFee(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, fee);
    }

    @Test
    @DisplayName("Test calculateTransactionFee for negative amount")
    void testCalculateTransactionFeeForNegativeAmount() {
        BigDecimal fee = paymentService.calculateTransactionFee(new BigDecimal("-100.00"));
        assertEquals(BigDecimal.ZERO, fee);
    }

    @Test
    @DisplayName("Test calculateTransactionFee minimum fee")
    void testCalculateTransactionFeeMinimumFee() {
        BigDecimal fee = paymentService.calculateTransactionFee(new BigDecimal("10.00"));
        assertEquals(BigDecimal.ONE, fee);
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints for zero amount")
    void testCalculateLoyaltyPointsForZeroAmount() {
        int points = paymentService.calculateLoyaltyPoints(BigDecimal.ZERO);
        assertEquals(0, points);
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints for negative amount")
    void testCalculateLoyaltyPointsForNegativeAmount() {
        int points = paymentService.calculateLoyaltyPoints(new BigDecimal("-100.00"));
        assertEquals(0, points);
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints with small order")
    void testCalculateLoyaltyPointsForSmallOrder() {
        int points = paymentService.calculateLoyaltyPoints(new BigDecimal("500.00"));
        assertEquals(5, points); // 5 base, no bonus
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints boundary at 1000")
    void testCalculateLoyaltyPointsBoundaryAt1000() {
        int points = paymentService.calculateLoyaltyPoints(new BigDecimal("1000.00"));
        assertEquals(30, points); // 10 base + 20 bonus
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints boundary at 2000")
    void testCalculateLoyaltyPointsBoundaryAt2000() {
        int points = paymentService.calculateLoyaltyPoints(new BigDecimal("2000.00"));
        assertEquals(50, points); // 20 base + 30 bonus
    }

    @Test
    @DisplayName("Test calculateLoyaltyPoints boundary at 5000")
    void testCalculateLoyaltyPointsBoundaryAt5000() {
        int points = paymentService.calculateLoyaltyPoints(new BigDecimal("5000.00"));
        assertEquals(150, points); // 50 base + 100 bonus
    }

    @Test
    @DisplayName("Test isPaymentMethodAvailable for valid method")
    void testIsPaymentMethodAvailableForValidMethod() {
        assertTrue(paymentService.isPaymentMethodAvailable(Order.PaymentMethod.CREDIT_CARD));
        assertTrue(paymentService.isPaymentMethodAvailable(Order.PaymentMethod.UPI));
    }

    @Test
    @DisplayName("Test isPaymentMethodAvailable for null method")
    void testIsPaymentMethodAvailableForNullMethod() {
        assertFalse(paymentService.isPaymentMethodAvailable(null));
    }

    @Test
    @DisplayName("Test getAccountBalance returns correct balance")
    void testGetAccountBalance() {
        paymentService.setAccountBalance("C001", new BigDecimal("5000.00"));
        assertEquals(new BigDecimal("5000.00"), paymentService.getAccountBalance("C001"));
    }

    @Test
    @DisplayName("Test getAccountBalance returns zero for non-existent customer")
    void testGetAccountBalanceForNonExistentCustomer() {
        assertEquals(BigDecimal.ZERO, paymentService.getAccountBalance("C999"));
    }

    @Test
    @DisplayName("Test getAccountBalance returns zero for null customerId")
    void testGetAccountBalanceForNullCustomerId() {
        assertEquals(BigDecimal.ZERO, paymentService.getAccountBalance(null));
    }

    @Test
    @DisplayName("Test getAccountBalance returns zero for empty customerId")
    void testGetAccountBalanceForEmptyCustomerId() {
        assertEquals(BigDecimal.ZERO, paymentService.getAccountBalance(""));
    }

    @Test
    @DisplayName("Test setAccountBalance successfully")
    void testSetAccountBalance() {
        paymentService.setAccountBalance("C001", new BigDecimal("3000.00"));
        assertEquals(new BigDecimal("3000.00"), paymentService.getAccountBalance("C001"));
    }

    @Test
    @DisplayName("Test getPaymentHistory returns history")
    void testGetPaymentHistory() {
        paymentService.processPayment(order, customer);
        String history = paymentService.getPaymentHistory("ORD001");
        assertNotNull(history);
    }

    @Test
    @DisplayName("Test clearPaymentData clears all data")
    void testClearPaymentData() {
        paymentService.setAccountBalance("C001", new BigDecimal("5000.00"));
        paymentService.processPayment(order, customer);
        
        paymentService.clearPaymentData();
        
        assertEquals(BigDecimal.ZERO, paymentService.getAccountBalance("C001"));
        assertNull(paymentService.getPaymentHistory("ORD001"));
    }

    @Test
    @DisplayName("Test PaymentService with custom transaction fee")
    void testPaymentServiceWithCustomTransactionFee() {
        PaymentService customService = new PaymentService(new BigDecimal("5.0"));
        BigDecimal fee = customService.calculateTransactionFee(new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("50.00"), fee);
    }
}
