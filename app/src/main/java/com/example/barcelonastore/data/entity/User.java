package com.example.barcelonastore.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String password;
    private String pin = "";
    private String fullName;
    private String role; // "Admin", "Cashier", "Supplier"
    private long lastClockIn;
    private boolean isVerified = true;
    private String companyName = "";

    private String uid = ""; // Firebase UID
    private String profileImageUrl = "";
    private String fcmToken = "";

    public User() {} // Required for Firestore

    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.pin = ""; 
        this.uid = "";
        this.profileImageUrl = "";
        this.isVerified = !"Admin".equalsIgnoreCase(role);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public long getLastClockIn() { return lastClockIn; }
    public void setLastClockIn(long lastClockIn) { this.lastClockIn = lastClockIn; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
