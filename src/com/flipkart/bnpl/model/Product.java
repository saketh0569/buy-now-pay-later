package com.flipkart.bnpl.model;

import java.util.Objects;

public class Product {
    private final String name;
    private int count;
    private final double price;

    public Product(String name, int count, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (count < 0) {
            throw new IllegalArgumentException("Product count cannot be negative");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        
        this.name = name.trim();
        this.count = count;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public double getPrice() {
        return price;
    }

    public void setCount(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Product count cannot be negative");
        }
        this.count = count;
    }

    public void reduceCount(int quantity) {
        if (quantity > this.count) {
            throw new IllegalArgumentException("Cannot reduce count by " + quantity + 
                ". Available count: " + this.count);
        }
        this.count -= quantity;
    }

    public void increaseCount(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity to increase cannot be negative");
        }
        this.count += quantity;
    }

    public boolean isAvailable(int requestedQuantity) {
        return this.count >= requestedQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(name, product.name);
    }

    @Override
    public String toString() {
        return name + " " + count + " " + price;
    }
}
