package com.flipkart.bnpl.service.impl;

import com.flipkart.bnpl.model.User;
import com.flipkart.bnpl.service.UserService;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UserServiceImpl implements UserService {
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final AtomicInteger userIdCounter = new AtomicInteger(1);

    @Override
    public String registerUser(String name, double bnplCreditLimit) {
        String userId = "USER_" + String.format("%04d", userIdCounter.getAndIncrement());
        User user = new User(userId, name, bnplCreditLimit);
        users.put(userId, user);
        return userId;
    }

    @Override
    public User getUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    @Override
    public void updateUserCreditLimit(String userId, double newLimit) {
        User user = getUser(userId);
        user.setBnplCreditLimit(newLimit);
    }

    @Override
    public boolean isUserBlacklisted(String userId) {
        User user = getUser(userId);
        return user.isBlacklisted();
    }

    @Override
    public void blacklistUser(String userId) {
        User user = getUser(userId);
        user.incrementDefaultedOrders();
    }

    @Override
    public void removeBlacklist(String userId) {
        User user = getUser(userId);
        user.resetDefaultedOrders();
    }
}
