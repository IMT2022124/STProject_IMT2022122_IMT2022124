package com.ecommerce.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

//Service for processing payments.
public class PaymentService {
    private Map<String, BigDecimal> accountBalances;
    private Map<String, String> paymentHistory;
    private BigDecimal transactionFeePercentage;

    public PaymentService() {
        this.accountBalances = new HashMap<>();
        this.paymentHistory = new HashMap<>();
        this.transactionFeePercentage = new BigDecimal("2.5"); // 2.5% transaction fee
    }

    public PaymentService(BigDecimal transactionFeePercentage) {
        this.accountBalances = new HashMap<>();
        this.paymentHistory = new HashMap<>();
        this.transactionFeePercentage = transactionFeePercentage;
    }

    //Processes a payment for an order.
    public boolean processPayment(Order order, Customer customer) {
        if (order == null || customer == null) {
            return false;
        }

        if (order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (order.isPaid()) {
            return false; // Already paid
        }

        boolean paymentSuccess = false;

        switch (order.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                paymentSuccess = processCardPayment(order);
                break;
            case NET_BANKING:
                paymentSuccess = processNetBankingPayment(order);
                break;
            case UPI:
                paymentSuccess = processUpiPayment(order);
                break;
            case CASH_ON_DELIVERY:
                paymentSuccess = processCashOnDelivery(order);
                break;
            default:
                paymentSuccess = false;
        }

        if (paymentSuccess) {
            order.setPaid(true);
            recordPayment(order.getOrderId(), order.getTotalAmount());
            
            // Award loyalty points
            int pointsToAward = calculateLoyaltyPoints(order.getTotalAmount());
            customer.addLoyaltyPoints(pointsToAward);
        }

        return paymentSuccess;
    }

    //Processes a card payment.
    private boolean processCardPayment(Order order) {
        // Simulate card validation
        return (order.getTotalAmount().compareTo(new BigDecimal("10000")) <= 0); // Exceeds card limit
    }

    //Processes a net banking payment.
    private boolean processNetBankingPayment(Order order) {
        String customerId = order.getCustomerId();
        BigDecimal balance = accountBalances.getOrDefault(customerId, BigDecimal.ZERO);
        
        if (balance.compareTo(order.getTotalAmount()) >= 0) {
            accountBalances.put(customerId, balance.subtract(order.getTotalAmount()));
            return true;
        }
        return false;
    }

    //Processes a UPI payment.
    private boolean processUpiPayment(Order order) {
        // Simulate UPI transaction
        return (order.getTotalAmount().compareTo(new BigDecimal("50000")) <= 0);
    }

    //Processes cash on delivery.
    private boolean processCashOnDelivery(Order order) {
        // COD is always approved but marked as unpaid
        return (order.getTotalAmount().compareTo(new BigDecimal("5000")) <= 0);
    }

    //Processes a refund for an order.
    public boolean processRefund(Order order) {
        if (order == null || !order.isPaid()) {
            return false;
        }

        if (!order.canBeRefunded()) {
            return false;
        }

        BigDecimal refundAmount = order.getTotalAmount();
        String customerId = order.getCustomerId();

        // Credit the refund amount to customer's account
        BigDecimal currentBalance = accountBalances.getOrDefault(customerId, BigDecimal.ZERO);
        accountBalances.put(customerId, currentBalance.add(refundAmount));

        order.setPaid(false);
        order.setStatus(Order.OrderStatus.REFUNDED);
        
        recordPayment(order.getOrderId() + "_REFUND", refundAmount.negate());
        
        return true;
    }

    //Calculates transaction fee.
    public BigDecimal calculateTransactionFee(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal fee = amount.multiply(transactionFeePercentage)
                               .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        
        // Minimum fee of 1.00
        if (fee.compareTo(BigDecimal.ONE) < 0) {
            return BigDecimal.ONE;
        }
        
        return fee;
    }

    //Calculates loyalty points for an order amount.
    public int calculateLoyaltyPoints(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        // 1 point per 100 rupees
        int basePoints = amount.divide(new BigDecimal("100"), RoundingMode.DOWN).intValue();
        
        // Bonus points for large orders
        if (amount.compareTo(new BigDecimal("5000")) >= 0) {
            basePoints += 100; // 100 bonus points
        } else if (amount.compareTo(new BigDecimal("2000")) >= 0) {
            basePoints += 30; // 30 bonus points
        } else if (amount.compareTo(new BigDecimal("1000")) >= 0) {
            basePoints += 20; // 20 bonus points
        }
        
        return basePoints;
    }

    //Validates payment method availability.
    public boolean isPaymentMethodAvailable(Order.PaymentMethod paymentMethod) {
        return (paymentMethod != null);
    }

    //Gets account balance for a customer.
    public BigDecimal getAccountBalance(String customerId) {
        if (customerId == null || customerId.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return accountBalances.getOrDefault(customerId, BigDecimal.ZERO);
    }

    //Sets account balance for a customer (for testing).
    public void setAccountBalance(String customerId, BigDecimal balance) {
        if (customerId != null && !customerId.isEmpty() && balance != null) {
            accountBalances.put(customerId, balance);
        }
    }

    //Records a payment transaction.
    private void recordPayment(String orderId, BigDecimal amount) {
        paymentHistory.put(orderId, amount.toString());
    }

    //Gets payment history for an order.
    public String getPaymentHistory(String orderId) {
        return paymentHistory.get(orderId);
    }

    //Clears all payment data (for testing).
    public void clearPaymentData() {
        accountBalances.clear();
        paymentHistory.clear();
    }
}
