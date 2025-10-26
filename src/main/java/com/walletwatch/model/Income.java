package com.walletwatch.model;

import java.sql.Date;
import java.sql.Timestamp;

/** Income record for database persistence. */
public class Income {
    private int id;
    private int userId;
    private final String source;
    private final double amount;
    private final Date date;
    private final String notes;
    private Timestamp createdAt;

    public Income(String source, double amount, Date date, String notes) {
        this.source = source; 
        this.amount = amount; 
        this.date = date; 
        this.notes = notes;
    }
    
    public Income(int id, int userId, String source, double amount, Date date, String notes, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.source = source;
        this.amount = amount;
        this.date = date;
        this.notes = notes;
        this.createdAt = createdAt;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getSource() { return source; }
    public double getAmount() { return amount; }
    public Date getDate() { return date; }
    public String getNotes() { return notes; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}


