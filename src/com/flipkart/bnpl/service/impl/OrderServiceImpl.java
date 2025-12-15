package com.flipkart.bnpl.service.impl;

import com.flipkart.bnpl.model.*;
import com.flipkart.bnpl.service.InventoryService;
import com.flipkart.bnpl.service.OrderService;
import com.flipkart.bnpl.service.UserService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, List<String>> userOrders = new ConcurrentHashMap<>();
    private final AtomicInteger orderIdCounter = new AtomicInteger(1);
    private final InventoryService inventoryService;
    private final UserService userService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public OrderServiceImpl(InventoryService inventoryService, UserService userService) {
        this.inventoryService = inventoryService;
        this.userService = userService;
    }

    @Override
    public String buy(String userId, Map<String, Integer> items, PaymentType paymentType, String dateStr) {
        User user = userService.getUser(userId);
        LocalDate orderDate = parseDate(dateStr);
        
        // Check if user is blacklisted for BNPL orders
        if (paymentType == PaymentType.BNPL && user.isBlacklisted()) {
            throw new IllegalStateException("User is blacklisted and cannot place BNPL orders");
        }
        
        // Validate inventory availability
        double totalAmount = calculateTotalAmount(items);
        
        // Check BNPL credit limit
        if (paymentType == PaymentType.BNPL && totalAmount > user.getAvailableBnplCredit()) {
            throw new IllegalArgumentException("Insufficient BNPL credit. Available: " + 
                user.getAvailableBnplCredit() + ", Required: " + totalAmount);
        }
        
        // Create order items
        List<OrderItem> orderItems = createOrderItems(items);
        
        // Generate order ID
        String orderId = "OD_" + String.format("%03d", orderIdCounter.getAndIncrement());
        
        // Create order
        Order order = new Order(orderId, userId, orderItems, paymentType, orderDate);
        
        // Process payment and inventory
        try {
            if (paymentType == PaymentType.BNPL) {
                user.deductBnplCredit(totalAmount);
            }
            
            inventoryService.reduceInventory(items);
            
            // Store order
            orders.put(orderId, order);
            userOrders.computeIfAbsent(userId, k -> new ArrayList<>()).add(orderId);
            
            return orderId;
            
        } catch (Exception e) {
            // Rollback on failure
            if (paymentType == PaymentType.BNPL) {
                user.restoreBnplCredit(totalAmount);
            }
            throw e;
        }
    }

    private double calculateTotalAmount(Map<String, Integer> items) {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            Product product = inventoryService.getProduct(productName);
            total += product.getPrice() * quantity;
        }
        return total;
    }

    private List<OrderItem> createOrderItems(Map<String, Integer> items) {
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            Product product = inventoryService.getProduct(productName);
            orderItems.add(new OrderItem(productName, quantity, product.getPrice()));
        }
        return orderItems;
    }

    @Override
    public List<Order> getOrderHistory(String userId) {
        List<String> orderIds = userOrders.getOrDefault(userId, Collections.emptyList());
        return orderIds.stream()
                      .map(orders::get)
                      .filter(Objects::nonNull)
                      .sorted(Comparator.comparing(Order::getOrderDate))
                      .collect(Collectors.toList());
    }

    @Override
    public void orderStatus(String userId) {
        User user = userService.getUser(userId);
        List<Order> orderHistory = getOrderHistory(userId);
        
        System.out.println(user.getAvailableBnplCredit() + "(BNPL Credit limit available)");
        
        if (orderHistory.isEmpty()) {
            System.out.println("No orders found for user: " + userId);
            return;
        }
        
        for (Order order : orderHistory) {
            System.out.println(order.toString());
        }
    }

    @Override
    public List<Order> getUserDues(String userId, String dateStr) {
        LocalDate currentDate = parseDate(dateStr);
        List<Order> orderHistory = getOrderHistory(userId);
        
        return orderHistory.stream()
                          .filter(order -> order.getPaymentType() == PaymentType.BNPL)
                          .filter(order -> order.getDueStatus() != DueStatus.PAID)
                          .filter(order -> !order.getOrderDate().isAfter(currentDate))
                          .peek(order -> order.updateDueStatus(currentDate))
                          .sorted(Comparator.comparing(Order::getOrderDate))
                          .collect(Collectors.toList());
    }

    @Override
    public void viewDues(String userId, String dateStr) {
        List<Order> dues = getUserDues(userId, dateStr);
        
        if (dues.isEmpty()) {
            System.out.println("[None]");
            return;
        }
        
        int counter = 1;
        for (Order order : dues) {
            System.out.println(counter + ". " + order.getOrderDate().format(DATE_FORMATTER));
            System.out.println(order.getPendingAmount());
            System.out.println("Due By: <" + order.getDueDate().format(DATE_FORMATTER) + "> " + 
                             order.getDueStatus());
            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Items: " + order.getItemsString());
            System.out.println();
            counter++;
        }
    }

    @Override
    public void clearDues(String userId, List<String> orderIds, String dateStr) {
        User user = userService.getUser(userId);
        parseDate(dateStr); // Validate date format
        
        double totalPayment = 0.0;
        List<Order> ordersToUpdate = new ArrayList<>();
        
        // Validate all orders exist and belong to user
        for (String orderId : orderIds) {
            Order order = getOrder(orderId);
            if (!order.getUserId().equals(userId)) {
                throw new IllegalArgumentException("Order " + orderId + " does not belong to user " + userId);
            }
            if (order.getDueStatus() == DueStatus.PAID) {
                throw new IllegalArgumentException("Order " + orderId + " is already paid");
            }
            ordersToUpdate.add(order);
            totalPayment += order.getPendingAmount();
        }
        
        // Process payments
        for (Order order : ordersToUpdate) {
            double pendingAmount = order.getPendingAmount();
            order.payDues(pendingAmount);
            user.restoreBnplCredit(pendingAmount);
        }
        
        System.out.println("Successfully cleared dues for orders: " + orderIds);
        System.out.println("Total amount paid: " + totalPayment);
    }

    @Override
    public Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        return order;
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected: dd-MMM-yyyy, got: " + dateStr);
        }
    }
}
