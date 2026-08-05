package com.example.smartwallet.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Transaction {

    @DocumentId
    private String id;
    private String userId;
    private String type;         // "income" or "expense"
    private String category;
    private String description;
    private double amount;

    @ServerTimestamp
    private Date createdAt;

    public Transaction() {}

    public Transaction(String userId, String type, String category,
                       String description, double amount) {
        this.userId      = userId;
        this.type        = type;
        this.category    = category;
        this.description = description;
        this.amount      = amount;
    }

    public boolean isIncome() {
        return "income".equalsIgnoreCase(type);
    }

    // Getters
    public String getId()          { return id; }
    public String getUserId()      { return userId; }
    public String getType()        { return type; }
    public String getCategory()    { return category; }
    public String getDescription() { return description; }
    public double getAmount()      { return amount; }
    public Date   getCreatedAt()   { return createdAt; }

    // Setters
    public void setId(String id)               { this.id = id; }
    public void setUserId(String userId)       { this.userId = userId; }
    public void setType(String type)           { this.type = type; }
    public void setCategory(String category)   { this.category = category; }
    public void setDescription(String d)       { this.description = d; }
    public void setAmount(double amount)       { this.amount = amount; }
    public void setCreatedAt(Date createdAt)   { this.createdAt = createdAt; }
}
