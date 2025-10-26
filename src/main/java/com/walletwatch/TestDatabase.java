package com.walletwatch;

import com.walletwatch.dao.DatabaseConnector;
import com.walletwatch.dao.ExpenseDAO;
import com.walletwatch.dao.IncomeDAO;
import com.walletwatch.dao.UserDAO;
import com.walletwatch.model.Expense;
import com.walletwatch.model.Income;
import com.walletwatch.model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Date;

public class TestDatabase {
    public static void main(String[] args) {
        System.out.println("=== Database Test ===");
        
        try {
            // Initialize database
            DatabaseConnector.getInstance().initializeDatabase();
            
            // Test user creation
            UserDAO userDAO = new UserDAO();
            User testUser = new User("Test User", "test@example.com", "password123");
            userDAO.addUser(testUser);
            
            // Get the user ID
            User retrievedUser = userDAO.getUserByEmail("test@example.com");
            if (retrievedUser != null) {
                System.out.println("User created with ID: " + retrievedUser.getId());
                
                // Test expense insertion
                ExpenseDAO expenseDAO = new ExpenseDAO();
                Expense testExpense = new Expense("Food", 50.0, new Date(System.currentTimeMillis()), "Test expense");
                expenseDAO.addExpense(testExpense, retrievedUser.getId());
                
                // Test income insertion
                IncomeDAO incomeDAO = new IncomeDAO();
                Income testIncome = new Income("Salary", 1000.0, new Date(System.currentTimeMillis()), "Test income");
                incomeDAO.addIncome(testIncome, retrievedUser.getId());
                
                // Verify data in database
                try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
                    System.out.println("\n=== Database Verification ===");
                    
                    // Check users
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                        if (rs.next()) {
                            System.out.println("Total users: " + rs.getInt(1));
                        }
                    }
                    
                    // Check expenses
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM expenses")) {
                        if (rs.next()) {
                            System.out.println("Total expenses: " + rs.getInt(1));
                        }
                    }
                    
                    // Check incomes
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM incomes")) {
                        if (rs.next()) {
                            System.out.println("Total incomes: " + rs.getInt(1));
                        }
                    }
                    
                    // Show actual data
                    System.out.println("\n=== Actual Data ===");
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT * FROM expenses")) {
                        while (rs.next()) {
                            System.out.println("Expense: ID=" + rs.getInt("id") + 
                                             ", User=" + rs.getInt("user_id") + 
                                             ", Amount=" + rs.getDouble("amount"));
                        }
                    }
                    
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT * FROM incomes")) {
                        while (rs.next()) {
                            System.out.println("Income: ID=" + rs.getInt("id") + 
                                             ", User=" + rs.getInt("user_id") + 
                                             ", Amount=" + rs.getDouble("amount"));
                        }
                    }
                }
            } else {
                System.err.println("Failed to create or retrieve user!");
            }
            
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

