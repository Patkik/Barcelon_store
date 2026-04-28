package com.example.barcelonastore.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class Notification {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String message;
    private long timestamp;
    private String senderId;
    private String senderName;
    private String receiverId; // Can be user ID or role name
    private boolean isRead;

    public Notification(String title, String message, long timestamp, String senderId, String senderName) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.senderId = senderId;
        this.senderName = senderName;
        this.isRead = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}
