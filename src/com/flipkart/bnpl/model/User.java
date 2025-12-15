package com.flipkart.bnpl.model;

import java.util.Objects;

public class User {
    private final String userId;
    private final String name;
    private double bnplCreditLimit;
    private double availableBnplCredit;
    private boolean isBlacklisted;
    private int defaultedOrdersCount;

    public User(String userId, String name, double bnplCreditLimit) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be null or empty");
        }
        if (bnplCreditLimit < 0) {
            throw new IllegalArgumentException("BNPL credit limit cannot be negative");
        }

        this.userId = userId.trim();
        this.name = name.trim();
        this.bnplCreditLimit = bnplCreditLimit;
        this.availableBnplCredit = bnplCreditLimit;
        this.isBlacklisted = false;
        this.defaultedOrdersCount = 0;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public double getBnplCreditLimit() {
        return bnplCreditLimit;
    }

    public double getAvailableBnplCredit() {
        return availableBnplCredit;
    }

    public boolean isBlacklisted() {
        return isBlacklisted;
    }

    public int getDefaultedOrdersCount() {
        return defaultedOrdersCount;
    }

    public void setBnplCreditLimit(double bnplCreditLimit) {
        if (bnplCreditLimit < 0) {
            throw new IllegalArgumentException("BNPL credit limit cannot be negative");
        }
        double difference = bnplCreditLimit - this.bnplCreditLimit;
        this.bnplCreditLimit = bnplCreditLimit;
        this.availableBnplCredit += difference;
    }

    public void deductBnplCredit(double amount) {
        if (amount > availableBnplCredit) {
            throw new IllegalArgumentException("Insufficient BNPL credit. Available: " + 
                availableBnplCredit + ", Required: " + amount);
        }
        this.availableBnplCredit -= amount;
    }

    public void restoreBnplCredit(double amount) {
        this.availableBnplCredit = Math.min(this.availableBnplCredit + amount, this.bnplCreditLimit);
    }

    public void incrementDefaultedOrders() {
        this.defaultedOrdersCount++;
        if (this.defaultedOrdersCount >= 3) {
            this.isBlacklisted = true;
        }
    }

    public void resetDefaultedOrders() {
        this.defaultedOrdersCount = 0;
        this.isBlacklisted = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", availableBnplCredit=" + availableBnplCredit +
                ", isBlacklisted=" + isBlacklisted +
                '}';
    }
}
