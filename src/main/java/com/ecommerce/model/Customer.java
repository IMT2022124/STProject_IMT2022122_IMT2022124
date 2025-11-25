package com.ecommerce.model;

import java.util.Objects;

//Represents a customer in the e-commerce system.
public class Customer {
    private String customerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private CustomerType customerType;
    private int loyaltyPoints;
    private boolean active;

    public enum CustomerType {
        REGULAR,
        SILVER,
        GOLD,
        PLATINUM
    }

    public Customer() {
    }

    public Customer(String customerId, String name, String email) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.customerType = CustomerType.REGULAR;
        this.loyaltyPoints = 0;
        this.active = true;
    }

    public Customer(String customerId, String name, String email, String phoneNumber, 
                   String address, CustomerType customerType) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.customerType = customerType;
        this.loyaltyPoints = 0;
        this.active = true;
    }

    // Getters and Setters
    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    //Adds loyalty points to the customer account.
    public void addLoyaltyPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        loyaltyPoints += points;
        updateCustomerType();
    }

    //Redeems loyalty points from the customer account.
    public boolean redeemLoyaltyPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        if (loyaltyPoints >= points) {
            loyaltyPoints -= points;
            return true;
        }
        return false;
    }

    //Updates customer type based on loyalty points.
    private void updateCustomerType() {
        if (loyaltyPoints >= 10000) {
            customerType = CustomerType.PLATINUM;
        } else if (loyaltyPoints >= 5000) {
            customerType = CustomerType.GOLD;
        } else if (loyaltyPoints >= 1000) {
            customerType = CustomerType.SILVER;
        } else {
            customerType = CustomerType.REGULAR;
        }
    }

    //Gets discount percentage based on customer type.
    public double getDiscountPercentage() {
        switch (customerType) {
            case PLATINUM:
                return 15.0;
            case GOLD:
                return 10.0;
            case SILVER:
                return 5.0;
            case REGULAR:
            default:
                return 0.0;
        }
    }

    //Checks if customer is eligible for free shipping.
    public boolean isEligibleForFreeShipping() {
        return customerType == CustomerType.GOLD || customerType == CustomerType.PLATINUM;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(customerId, customer.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId='" + customerId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", customerType=" + customerType +
                ", loyaltyPoints=" + loyaltyPoints +
                '}';
    }
}
