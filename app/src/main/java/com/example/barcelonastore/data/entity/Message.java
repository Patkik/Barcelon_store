package com.example.barcelonastore.data.entity;

import com.google.firebase.Timestamp;

public class Message {
    private String senderId;
    private String receiverId;
    private String messageText;
    private Timestamp timestamp;

    public Message() {} // Required for Firestore

    public Message(String senderId, String receiverId, String messageText, Timestamp timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
