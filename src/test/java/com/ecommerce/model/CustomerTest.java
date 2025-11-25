package com.ecommerce.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Customer Unit Tests")
class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer("C001", "John Doe", "john@example.com");
    }

    @Test
    @DisplayName("Test addLoyaltyPoints increases points")
    void testAddLoyaltyPoints() {
        customer.addLoyaltyPoints(500);
        assertEquals(500, customer.getLoyaltyPoints());
    }

    @Test
    @DisplayName("Test addLoyaltyPoints throws exception for negative points")
    void testAddLoyaltyPointsThrowsExceptionForNegative() {
        assertThrows(IllegalArgumentException.class, () -> customer.addLoyaltyPoints(-100));
    }

    @Test
    @DisplayName("Test addLoyaltyPoints with zero points")
    void testAddLoyaltyPointsWithZero() {
        customer.addLoyaltyPoints(0);
        assertEquals(0, customer.getLoyaltyPoints());
        assertEquals(Customer.CustomerType.REGULAR, customer.getCustomerType());
    }

    @Test
    @DisplayName("Test customer upgraded to SILVER at 1000 points")
    void testUpgradeToSilver() {
        customer.addLoyaltyPoints(1000);
        assertEquals(Customer.CustomerType.SILVER, customer.getCustomerType());
    }

    @Test
    @DisplayName("Test customer upgraded to GOLD at 5000 points")
    void testUpgradeToGold() {
        customer.addLoyaltyPoints(5000);
        assertEquals(Customer.CustomerType.GOLD, customer.getCustomerType());
    }

    @Test
    @DisplayName("Test customer upgraded to PLATINUM at 10000 points")
    void testUpgradeToPlatinum() {
        customer.addLoyaltyPoints(10000);
        assertEquals(Customer.CustomerType.PLATINUM, customer.getCustomerType());
    }

    @Test
    @DisplayName("Test customer stays REGULAR below 1000 points")
    void testStaysRegular() {
        customer.addLoyaltyPoints(999);
        assertEquals(Customer.CustomerType.REGULAR, customer.getCustomerType());
    }

    @ParameterizedTest
    @CsvSource({
        "1000, 500, true, 500",   // Successfully redeem 500 from 1000
        "300, 500, false, 300",    // Insufficient points
        "100, 0, true, 100",       // Redeem zero points
        "500, 500, true, 0"        // Redeem exact amount
    })
    @DisplayName("Test redeemLoyaltyPoints with various scenarios")
    void testRedeemLoyaltyPoints(int initialPoints, int pointsToRedeem, boolean expectedResult, int expectedFinalPoints) {
        customer.addLoyaltyPoints(initialPoints);
        boolean result = customer.redeemLoyaltyPoints(pointsToRedeem);
        assertEquals(expectedResult, result);
        assertEquals(expectedFinalPoints, customer.getLoyaltyPoints());
    }

    @Test
    @DisplayName("Test redeemLoyaltyPoints throws exception for negative points")
    void testRedeemLoyaltyPointsThrowsExceptionForNegative() {
        assertThrows(IllegalArgumentException.class, () -> customer.redeemLoyaltyPoints(-100));
    }

    @Test
    @DisplayName("Test getDiscountPercentage for REGULAR customer")
    void testGetDiscountPercentageForRegular() {
        assertEquals(0.0, customer.getDiscountPercentage());
    }

    @Test
    @DisplayName("Test getDiscountPercentage for SILVER customer")
    void testGetDiscountPercentageForSilver() {
        customer.addLoyaltyPoints(1000);
        assertEquals(5.0, customer.getDiscountPercentage());
    }

    @Test
    @DisplayName("Test getDiscountPercentage for GOLD customer")
    void testGetDiscountPercentageForGold() {
        customer.addLoyaltyPoints(5000);
        assertEquals(10.0, customer.getDiscountPercentage());
    }

    @Test
    @DisplayName("Test getDiscountPercentage for PLATINUM customer")
    void testGetDiscountPercentageForPlatinum() {
        customer.addLoyaltyPoints(10000);
        assertEquals(15.0, customer.getDiscountPercentage());
    }

    @Test
    @DisplayName("Test isEligibleForFreeShipping for REGULAR customer")
    void testIsEligibleForFreeShippingForRegular() {
        assertFalse(customer.isEligibleForFreeShipping());
    }

    @Test
    @DisplayName("Test isEligibleForFreeShipping for SILVER customer")
    void testIsEligibleForFreeShippingForSilver() {
        customer.addLoyaltyPoints(1000);
        assertFalse(customer.isEligibleForFreeShipping());
    }

    @Test
    @DisplayName("Test isEligibleForFreeShipping for GOLD customer")
    void testIsEligibleForFreeShippingForGold() {
        customer.addLoyaltyPoints(5000);
        assertTrue(customer.isEligibleForFreeShipping());
    }

    @Test
    @DisplayName("Test isEligibleForFreeShipping for PLATINUM customer")
    void testIsEligibleForFreeShippingForPlatinum() {
        customer.addLoyaltyPoints(10000);
        assertTrue(customer.isEligibleForFreeShipping());
    }

    @Test
    @DisplayName("Test customer equality based on customerId")
    void testCustomerEquality() {
        Customer customer1 = new Customer("C001", "John Doe", "john@example.com");
        Customer customer2 = new Customer("C001", "Jane Doe", "jane@example.com");
        assertEquals(customer1, customer2);
    }

    @Test
    @DisplayName("Test customer inequality")
    void testCustomerInequality() {
        Customer customer1 = new Customer("C001", "John Doe", "john@example.com");
        Customer customer2 = new Customer("C002", "John Doe", "john@example.com");
        assertNotEquals(customer1, customer2);
    }

    @Test
    @DisplayName("Test customer hashCode consistency")
    void testCustomerHashCode() {
        Customer customer1 = new Customer("C001", "John Doe", "john@example.com");
        Customer customer2 = new Customer("C001", "Jane Doe", "jane@example.com");
        assertEquals(customer1.hashCode(), customer2.hashCode());
    }

    @Test
    @DisplayName("Test customer toString")
    void testCustomerToString() {
        String toString = customer.toString();
        assertTrue(toString.contains("C001"));
        assertTrue(toString.contains("John Doe"));
    }

    @Test
    @DisplayName("Test boundary at 4999 points stays SILVER")
    void testBoundaryAt4999Points() {
        customer.addLoyaltyPoints(4999);
        assertEquals(Customer.CustomerType.SILVER, customer.getCustomerType());
    }

    @Test
    @DisplayName("Test boundary at 9999 points stays GOLD")
    void testBoundaryAt9999Points() {
        customer.addLoyaltyPoints(9999);
        assertEquals(Customer.CustomerType.GOLD, customer.getCustomerType());
    }
}
