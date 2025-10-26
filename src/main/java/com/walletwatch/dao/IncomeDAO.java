package com.walletwatch.dao;

import com.walletwatch.model.Income;
import com.walletwatch.util.SecurityUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * IncomeDAO handles database operations for Income entities.
 */
public class IncomeDAO {
    private final DatabaseConnector dbConnector;

    public IncomeDAO() {
        this.dbConnector = DatabaseConnector.getInstance();
    }

    public void addIncome(Income income, int userId) {
        String sql = "INSERT INTO incomes (user_id, source, amount, date, notes) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnector.getConnection()) {
            // Ensure auto-commit is enabled
            conn.setAutoCommit(true);
            
            System.out.println("Database connection established for income");
            System.out.println("Auto-commit enabled: " + conn.getAutoCommit());
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                // Encrypt sensitive data
                stmt.setString(2, SecurityUtils.encrypt(income.getSource()));
                stmt.setDouble(3, income.getAmount());
                stmt.setDate(4, income.getDate());
                // Encrypt notes if not null
                String encryptedNotes = income.getNotes() != null ? SecurityUtils.encrypt(income.getNotes()) : null;
                stmt.setString(5, encryptedNotes);
                
                int rowsAffected = stmt.executeUpdate();
                System.out.println("Income inserted successfully. Rows affected: " + rowsAffected);
                
                // Verify the insert by checking if data exists
                String verifySql = "SELECT COUNT(*) FROM incomes WHERE user_id = ?";
                try (PreparedStatement verifyStmt = conn.prepareStatement(verifySql)) {
                    verifyStmt.setInt(1, userId);
                    try (var rs = verifyStmt.executeQuery()) {
                        if (rs.next()) {
                            int count = rs.getInt(1);
                            System.out.println("Total incomes for user " + userId + ": " + count);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding income: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Income> getIncomesByUser(int userId) {
        List<Income> incomes = new ArrayList<>();
        String sql = "SELECT * FROM incomes WHERE user_id = ? ORDER BY date DESC";
        
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Decrypt sensitive data when retrieving
                String decryptedSource = SecurityUtils.decrypt(rs.getString("source"));
                String decryptedNotes = rs.getString("notes");
                if (decryptedNotes != null) {
                    decryptedNotes = SecurityUtils.decrypt(decryptedNotes);
                }
                
                Income income = new Income(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    decryptedSource,
                    rs.getDouble("amount"),
                    rs.getDate("date"),
                    decryptedNotes,
                    rs.getTimestamp("created_at")
                );
                incomes.add(income);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving incomes: " + e.getMessage());
        }
        
        return incomes;
    }

    public List<Income> getIncomesByUserAndMonth(int userId, int year, int month) {
        List<Income> incomes = new ArrayList<>();
        String sql = "SELECT * FROM incomes WHERE user_id = ? AND EXTRACT(YEAR FROM date) = ? AND EXTRACT(MONTH FROM date) = ? ORDER BY date DESC";
        
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, year);
            stmt.setInt(3, month);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Decrypt sensitive data when retrieving
                String decryptedSource = SecurityUtils.decrypt(rs.getString("source"));
                String decryptedNotes = rs.getString("notes");
                if (decryptedNotes != null) {
                    decryptedNotes = SecurityUtils.decrypt(decryptedNotes);
                }
                
                Income income = new Income(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    decryptedSource,
                    rs.getDouble("amount"),
                    rs.getDate("date"),
                    decryptedNotes,
                    rs.getTimestamp("created_at")
                );
                incomes.add(income);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving incomes by month: " + e.getMessage());
        }
        
        return incomes;
    }

    public void deleteIncome(int incomeId) {
        String sql = "DELETE FROM incomes WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, incomeId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting income: " + e.getMessage());
        }
    }
}


