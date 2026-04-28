package com.example.barcelonastore.data.entity;

public class ChatMessage {
    private String receiverId; // Firebase UID
    private String senderName; // Full Name for display
    private String lastMessage;
    private String time;
    private int profileImage;

    public ChatMessage(String receiverId, String senderName, String lastMessage, String time, int profileImage) {
        this.receiverId = receiverId;
        this.senderName = senderName;
        this.lastMessage = lastMessage;
        this.time = time;
        this.profileImage = profileImage;
    }

    public String getReceiverId() { return receiverId; }
    public String getSenderName() { return senderName; }
    public String getLastMessage() { return lastMessage; }
    public String getTime() { return time; }
    public int getProfileImage() { return profileImage; }
}
