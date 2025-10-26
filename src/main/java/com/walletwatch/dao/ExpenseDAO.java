package com.walletwatch.dao;

import com.walletwatch.model.Expense;
import com.walletwatch.util.SecurityUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * ExpenseDAO handles database operations for Expense entities.
 */
public class ExpenseDAO {
    private final DatabaseConnector dbConnector;

    public ExpenseDAO() {
        this.dbConnector = DatabaseConnector.getInstance();
    }

    public void addExpense(Expense expense, int userId) {
        String sql = "INSERT INTO expenses (user_id, category, amount, date, notes) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnector.getConnection()) {
            // Ensure auto-commit is enabled
            conn.setAutoCommit(true);
            
            System.out.println("Database connection established for expense");
            System.out.println("Auto-commit enabled: " + conn.getAutoCommit());
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                System.out.println("Setting parameters for expense insertion...");
                stmt.setInt(1, userId);
                System.out.println("User ID: " + userId);
                
                // Encrypt sensitive data
                String encryptedCategory = SecurityUtils.encrypt(expense.getCategory());
                stmt.setString(2, encryptedCategory);
                System.out.println("Category: " + expense.getCategory() + " -> encrypted");
                
                stmt.setDouble(3, expense.getAmount());
                System.out.println("Amount: " + expense.getAmount());
                
                stmt.setDate(4, expense.getDate());
                System.out.println("Date: " + expense.getDate());
                
                // Encrypt notes if not null
                String encryptedNotes = expense.getNotes() != null ? SecurityUtils.encrypt(expense.getNotes()) : null;
                stmt.setString(5, encryptedNotes);
                System.out.println("Notes: " + expense.getNotes() + " -> encrypted");
                
                System.out.println("Executing INSERT statement...");
                int rowsAffected = stmt.executeUpdate();
                System.out.println("Expense inserted successfully. Rows affected: " + rowsAffected);
                
                if (rowsAffected == 0) {
                    System.err.println("WARNING: No rows were affected by the INSERT!");
                }
                
                // Verify the insert by checking if data exists
                String verifySql = "SELECT COUNT(*) FROM expenses WHERE user_id = ?";
                try (PreparedStatement verifyStmt = conn.prepareStatement(verifySql)) {
                    verifyStmt.setInt(1, userId);
                    try (var rs = verifyStmt.executeQuery()) {
                        if (rs.next()) {
                            int count = rs.getInt(1);
                            System.out.println("Total expenses for user " + userId + ": " + count);
                        }
                    }
                }
                
                // Also check if the user exists
                String userCheckSql = "SELECT id, name FROM users WHERE id = ?";
                try (PreparedStatement userStmt = conn.prepareStatement(userCheckSql)) {
                    userStmt.setInt(1, userId);
                    try (var rs = userStmt.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("User exists: ID=" + rs.getInt("id") + ", Name=" + rs.getString("name"));
                        } else {
                            System.err.println("ERROR: User with ID " + userId + " does not exist!");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding expense: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Expense> getExpensesByUser(int userId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id = ? ORDER BY date DESC";
        
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Decrypt sensitive data when retrieving
                String decryptedCategory = SecurityUtils.decrypt(rs.getString("category"));
                String decryptedNotes = rs.getString("notes");
                if (decryptedNotes != null) {
                    decryptedNotes = SecurityUtils.decrypt(decryptedNotes);
                }
                
                Expense expense = new Expense(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    decryptedCategory,
                    rs.getDouble("amount"),
                    rs.getDate("date"),
                    decryptedNotes,
                    rs.getTimestamp("created_at")
                );
                expenses.add(expense);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving expenses: " + e.getMessage());
        }
        
        return expenses;
    }

    public List<Expense> getExpensesByUserAndMonth(int userId, int year, int month) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id = ? AND EXTRACT(YEAR FROM date) = ? AND EXTRACT(MONTH FROM date) = ? ORDER BY date DESC";
        
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, year);
            stmt.setInt(3, month);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Decrypt sensitive data when retrieving
                String decryptedCategory = SecurityUtils.decrypt(rs.getString("category"));
                String decryptedNotes = rs.getString("notes");
                if (decryptedNotes != null) {
                    decryptedNotes = SecurityUtils.decrypt(decryptedNotes);
                }
                
                Expense expense = new Expense(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    decryptedCategory,
                    rs.getDouble("amount"),
                    rs.getDate("date"),
                    decryptedNotes,
                    rs.getTimestamp("created_at")
                );
                expenses.add(expense);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving expenses by month: " + e.getMessage());
        }
        
        return expenses;
    }

    public void deleteExpense(int expenseId) {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, expenseId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting expense: " + e.getMessage());
        }
    }
}


