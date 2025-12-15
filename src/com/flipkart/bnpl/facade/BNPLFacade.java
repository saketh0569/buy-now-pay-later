package com.flipkart.bnpl.facade;

import com.flipkart.bnpl.model.PaymentType;
import com.flipkart.bnpl.service.InventoryService;
import com.flipkart.bnpl.service.OrderService;
import com.flipkart.bnpl.service.UserService;
import com.flipkart.bnpl.service.impl.InventoryServiceImpl;
import com.flipkart.bnpl.service.impl.OrderServiceImpl;
import com.flipkart.bnpl.service.impl.UserServiceImpl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BNPLFacade {
    private final InventoryService inventoryService;
    private final UserService userService;
    private final OrderService orderService;

    public BNPLFacade() {
        this.inventoryService = new InventoryServiceImpl();
        this.userService = new UserServiceImpl();
        this.orderService = new OrderServiceImpl(inventoryService, userService);
    }

    public void seedInventory(String... productData) {
        inventoryService.seedInventory(productData);
    }

    public void viewInventory() {
        inventoryService.viewInventory();
    }

    public String registerUser(String name, double bnplCreditLimit) {
        return userService.registerUser(name, bnplCreditLimit);
    }

    public String buy(String userId, String itemsStr, String paymentTypeStr, String dateStr) {
        Map<String, Integer> items = parseItems(itemsStr);
        PaymentType paymentType = PaymentType.valueOf(paymentTypeStr.toUpperCase());
        return orderService.buy(userId, items, paymentType, dateStr);
    }

    public void orderStatus(String userId) {
        orderService.orderStatus(userId);
    }

    public void viewDues(String userId, String dateStr) {
        orderService.viewDues(userId, dateStr);
    }

    public void clearDues(String userId, String orderIdsStr, String dateStr) {
        List<String> orderIds = Arrays.asList(orderIdsStr.split(","));
        orderService.clearDues(userId, orderIds, dateStr);
    }

    public void addInventory(String name, int count, double price) {
        inventoryService.addProduct(name, count, price);
    }

    public void removeInventory(String name) {
        inventoryService.removeProduct(name);
    }

    private Map<String, Integer> parseItems(String itemsStr) {
        Map<String, Integer> items = new HashMap<>();
        
        // Remove outer parentheses and split by >,<
        String cleanStr = itemsStr.trim();
        if (cleanStr.startsWith("(") && cleanStr.endsWith(")")) {
            cleanStr = cleanStr.substring(1, cleanStr.length() - 1);
        }
        
        String[] itemPairs = cleanStr.split(">,\\s*<");
        
        for (String pair : itemPairs) {
            // Remove < and > if present
            pair = pair.replaceAll("[<>]", "").trim();
            String[] parts = pair.split(",");
            
            if (parts.length == 2) {
                String productName = parts[0].trim();
                int quantity = Integer.parseInt(parts[1].trim());
                items.put(productName, quantity);
            }
        }
        
        return items;
    }
}
