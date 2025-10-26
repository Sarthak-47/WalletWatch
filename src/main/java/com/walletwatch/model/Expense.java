package com.walletwatch.model;

import java.sql.Date;
import java.sql.Timestamp;

/** Expense record for database persistence. */
public class Expense {
    private int id;
    private int userId;
    private final String category;
    private final double amount;
    private final Date date;
    private final String notes;
    private Timestamp createdAt;

    public Expense(String category, double amount, Date date, String notes) {
        this.category = category; 
        this.amount = amount; 
        this.date = date; 
        this.notes = notes;
    }
    
    public Expense(int id, int userId, String category, double amount, Date date, String notes, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.notes = notes;
        this.createdAt = createdAt;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public Date getDate() { return date; }
    public String getNotes() { return notes; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}


