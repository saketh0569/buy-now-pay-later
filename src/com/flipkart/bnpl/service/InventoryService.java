package com.flipkart.bnpl.service;

import com.flipkart.bnpl.model.Product;
import java.util.List;
import java.util.Map;

public interface InventoryService {
    void seedInventory(String... productData);
    void addProduct(String name, int count, double price);
    void removeProduct(String name);
    void updateProductCount(String name, int count);
    Product getProduct(String name);
    List<Product> getAllProducts();
    void viewInventory();
    boolean isProductAvailable(String name, int quantity);
    void reduceInventory(Map<String, Integer> items);
    void restoreInventory(Map<String, Integer> items);
}
