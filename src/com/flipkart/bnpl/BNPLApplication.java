package com.flipkart.bnpl;

import com.flipkart.bnpl.facade.BNPLFacade;

public class BNPLApplication {
    public static void main(String[] args) {
        BNPLFacade bnplSystem = new BNPLFacade();
        
        System.out.println("=== Flipkart BNPL System Demo ===\n");
        
        try {
            // 1. Seed Inventory
            System.out.println("1. Seeding Inventory:");
            bnplSystem.seedInventory("Shoes 5 200", "Watch 10 1000", "T-Shirt 14 2000");
            System.out.println("Inventory seeded successfully.\n");
            
            // 2. View Inventory
            System.out.println("2. Current Inventory:");
            bnplSystem.viewInventory();
            System.out.println();
            
            // 3. Register User
            System.out.println("3. Registering User:");
            String userId = bnplSystem.registerUser("Akshay", 5000);
            System.out.println("User registered with ID: " + userId + "\n");
            
            // 4. Buy with BNPL
            System.out.println("4. Placing BNPL Order:");
            String orderId = bnplSystem.buy(userId, "(<Shoes,2>,<Watch,1>)", "BNPL", "20-Oct-2021");
            System.out.println("Order placed successfully. Order ID: " + orderId + "\n");
            
            // 5. View Inventory after purchase
            System.out.println("5. Inventory after purchase:");
            bnplSystem.viewInventory();
            System.out.println();
            
            // 6. View Order Status
            System.out.println("6. Order Status for user " + userId + ":");
            bnplSystem.orderStatus(userId);
            System.out.println();
            
            // 7. View Dues (before due date)
            System.out.println("7. Viewing dues before due date (21-Oct-2021):");
            bnplSystem.viewDues(userId, "21-Oct-2021");
            System.out.println();
            
            // 8. View Dues (after due date - delayed)
            System.out.println("8. Viewing dues after due date (21-Nov-2021):");
            bnplSystem.viewDues(userId, "21-Nov-2021");
            System.out.println();
            
            // 9. Clear Dues
            System.out.println("9. Clearing dues for order " + orderId + ":");
            bnplSystem.clearDues(userId, orderId, "19-Nov-2021");
            System.out.println();
            
            // 10. View Dues after payment
            System.out.println("10. Viewing dues after payment:");
            bnplSystem.viewDues(userId, "20-Nov-2021");
            System.out.println();
            
            // 11. Demonstrate additional features
            System.out.println("11. Additional Demo - Multiple Orders and Blacklisting:");
            
            // Register another user
            String userId2 = bnplSystem.registerUser("Priya", 30000);
            System.out.println("New user registered: " + userId2);
            
            // Place multiple BNPL orders
            String order1 = bnplSystem.buy(userId2, "(<T-Shirt,1>)", "BNPL", "01-Nov-2021");
            String order2 = bnplSystem.buy(userId2, "(<Shoes,1>)", "BNPL", "05-Nov-2021");
            String order3 = bnplSystem.buy(userId2, "(<Watch,1>)", "BNPL", "10-Nov-2021");
            
            System.out.println("Placed 3 orders: " + order1 + ", " + order2 + ", " + order3);
            
            // View order status
            System.out.println("\nOrder status for " + userId2 + ":");
            bnplSystem.orderStatus(userId2);
            
            // View dues for the second user
            System.out.println("\nDues for " + userId2 + " (after 30 days):");
            bnplSystem.viewDues(userId2, "15-Dec-2021");
            
            // Demonstrate inventory management
            System.out.println("\n12. Inventory Management Demo:");
            System.out.println("Adding new product:");
            bnplSystem.addInventory("Laptop", 5, 50000);
            bnplSystem.viewInventory();
            

        } catch (Exception e) {
            System.err.println("Error occurred: " + e.getMessage());
            // e.printStackTrace();
        }
    }
}
