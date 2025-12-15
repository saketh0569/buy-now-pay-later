package com.flipkart.bnpl.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Order {
    private final String orderId;
    private final String userId;
    private final List<OrderItem> items;
    private final PaymentType paymentType;
    private final LocalDate orderDate;
    private final double totalAmount;
    private final LocalDate dueDate;
    private DueStatus dueStatus;
    private double pendingAmount;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public Order(String orderId, String userId, List<OrderItem> items, 
                PaymentType paymentType, LocalDate orderDate) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be null or empty");
        }
        if (paymentType == null) {
            throw new IllegalArgumentException("Payment type cannot be null");
        }
        if (orderDate == null) {
            throw new IllegalArgumentException("Order date cannot be null");
        }

        this.orderId = orderId.trim();
        this.userId = userId.trim();
        this.items = List.copyOf(items);
        this.paymentType = paymentType;
        this.orderDate = orderDate;
        this.totalAmount = items.stream().mapToDouble(OrderItem::getTotalPrice).sum();
        
        if (paymentType == PaymentType.BNPL) {
            this.dueDate = orderDate.plusDays(30);
            this.dueStatus = DueStatus.PENDING;
            this.pendingAmount = this.totalAmount;
        } else {
            this.dueDate = null;
            this.dueStatus = DueStatus.PAID;
            this.pendingAmount = 0.0;
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public DueStatus getDueStatus() {
        return dueStatus;
    }

    public double getPendingAmount() {
        return pendingAmount;
    }

    public void payDues(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        if (amount > pendingAmount) {
            throw new IllegalArgumentException("Payment amount cannot exceed pending amount");
        }
        
        this.pendingAmount -= amount;
        if (this.pendingAmount == 0) {
            this.dueStatus = DueStatus.PAID;
        }
    }

    public void updateDueStatus(LocalDate currentDate) {
        if (paymentType == PaymentType.BNPL && dueStatus == DueStatus.PENDING) {
            if (currentDate.isAfter(dueDate)) {
                this.dueStatus = DueStatus.DELAYED;
            }
        }
    }

    public boolean isDelayed(LocalDate currentDate) {
        return paymentType == PaymentType.BNPL && 
               dueStatus != DueStatus.PAID && 
               currentDate.isAfter(dueDate);
    }

    public String getItemsString() {
        return items.stream()
                   .map(OrderItem::toString)
                   .collect(Collectors.joining(","));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public String toString() {
        return orderDate.format(DATE_FORMATTER) + " " + paymentType + " " + 
               getItemsString() + " " + totalAmount + "(amount)";
    }
}
