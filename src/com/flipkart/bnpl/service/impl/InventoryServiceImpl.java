package com.flipkart.bnpl.service.impl;

import com.flipkart.bnpl.model.Product;
import com.flipkart.bnpl.service.InventoryService;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryServiceImpl implements InventoryService {
    private final Map<String, Product> inventory = new ConcurrentHashMap<>();

    @Override
    public void seedInventory(String... productData) {
        for (String data : productData) {
            parseAndAddProduct(data);
        }
    }

    private void parseAndAddProduct(String productData) {
        String[] parts = productData.trim().split("\\s+");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid product data format. Expected: 'name count price'");
        }
        
        try {
            String name = parts[0];
            int count = Integer.parseInt(parts[1]);
            double price = Double.parseDouble(parts[2]);
            addProduct(name, count, price);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format in product data: " + productData);
        }
    }

    @Override
    public void addProduct(String name, int count, double price) {
        if (inventory.containsKey(name)) {
            Product existingProduct = inventory.get(name);
            existingProduct.increaseCount(count);
        } else {
            Product product = new Product(name, count, price);
            inventory.put(name, product);
        }
    }

    @Override
    public void removeProduct(String name) {
        if (!inventory.containsKey(name)) {
            throw new IllegalArgumentException("Product not found: " + name);
        }
        inventory.remove(name);
    }

    @Override
    public void updateProductCount(String name, int count) {
        Product product = getProduct(name);
        product.setCount(count);
    }

    @Override
    public Product getProduct(String name) {
        Product product = inventory.get(name);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + name);
        }
        return product;
    }

    @Override
    public List<Product> getAllProducts() {
        return new ArrayList<>(inventory.values());
    }

    @Override
    public void viewInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty");
            return;
        }
        System.out.println("\nCurrent Inventory is: ");
        inventory.values().stream()
                .sorted(Comparator.comparing(Product::getName))
                .forEach(System.out::println);
    }

    @Override
    public boolean isProductAvailable(String name, int quantity) {
        Product product = inventory.get(name);
        return product != null && product.isAvailable(quantity);
    }

    @Override
    public void reduceInventory(Map<String, Integer> items) {
        // First validate all items are available
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            
            if (!isProductAvailable(productName, quantity)) {
                Product product = inventory.get(productName);
                if (product == null) {
                    throw new IllegalArgumentException("Product not found: " + productName);
                } else {
                    throw new IllegalArgumentException("Insufficient inventory for " + productName + 
                        ". Available: " + product.getCount() + ", Required: " + quantity);
                }
            }
        }
        
        // If all validations pass, reduce inventory
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            Product product = inventory.get(productName);
            product.reduceCount(quantity);
        }
    }

    @Override
    public void restoreInventory(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            Product product = inventory.get(productName);
            if (product != null) {
                product.increaseCount(quantity);
            }
        }
    }
}
