package com.flipkart.bnpl.service;

import com.flipkart.bnpl.model.Order;
import com.flipkart.bnpl.model.PaymentType;
import java.util.List;
import java.util.Map;

public interface OrderService {
    String buy(String userId, Map<String, Integer> items, PaymentType paymentType, String dateStr);
    List<Order> getOrderHistory(String userId);
    void orderStatus(String userId);
    List<Order> getUserDues(String userId, String dateStr);
    void viewDues(String userId, String dateStr);
    void clearDues(String userId, List<String> orderIds, String dateStr);
    Order getOrder(String orderId);
}
