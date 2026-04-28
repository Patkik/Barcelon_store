package com.example.barcelonastore.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchase_orders")
public class PurchaseOrder {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String itemName;
    private int quantity;
    private String status; // Pending, Confirmed, Shipped, Delivered
    private String supplierUsername;
    private long orderDate;
    private long deliveryDate;
    private String adminUsername;

    public PurchaseOrder() {
        this.status = "Pending";
        this.orderDate = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSupplierUsername() { return supplierUsername; }
    public void setSupplierUsername(String supplierUsername) { this.supplierUsername = supplierUsername; }
    public long getOrderDate() { return orderDate; }
    public void setOrderDate(long orderDate) { this.orderDate = orderDate; }
    public long getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(long deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getAdminUsername() { return adminUsername; }
    public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }
}
