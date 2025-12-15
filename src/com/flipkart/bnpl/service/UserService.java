package com.flipkart.bnpl.service;

import com.flipkart.bnpl.model.User;
import java.util.List;

public interface UserService {
    String registerUser(String name, double bnplCreditLimit);
    User getUser(String userId);
    List<User> getAllUsers();
    void updateUserCreditLimit(String userId, double newLimit);
    boolean isUserBlacklisted(String userId);
    void blacklistUser(String userId);
    void removeBlacklist(String userId);
}
