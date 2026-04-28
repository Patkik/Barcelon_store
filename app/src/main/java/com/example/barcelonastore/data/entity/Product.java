package com.example.barcelonastore.data.entity;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.firebase.database.Exclude;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "products",
        foreignKeys = @ForeignKey(
            entity = Supplier.class,
            parentColumns = "id",
            childColumns = "supplierId",
            onDelete = ForeignKey.SET_NULL
        ),
        indices = {@Index("supplierId")})
public class Product {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @SerializedName("name")
    private String name;
    
    @Nullable
    @SerializedName("description")
    private String description;
    
    @SerializedName("price")
    private double defaultPrice;
    
    @SerializedName("wholesale_cost")
    private double wholesaleCost;
    
    @SerializedName("stock")
    private int currentStock;
    
    @SerializedName("min_stock")
    private int minStockThreshold;
    
    @Nullable
    @SerializedName("image_url")
    private String imageUrl;
    @Nullable
    private Long supplierId;
    @Nullable
    private String supplierName;
    @Nullable
    private String supplierPhone;
    @Nullable
    private String supplierEmail;
    private long createdAt;
    private long updatedAt;

    public Product() {} // Required for Firestore

    public Product(String name, @Nullable String description, double defaultPrice, double wholesaleCost, int currentStock, int minStockThreshold, @Nullable Long supplierId) {
        this.name = name;
        this.description = description != null ? description : "";
        this.defaultPrice = defaultPrice;
        this.wholesaleCost = wholesaleCost;
        this.currentStock = currentStock;
        this.minStockThreshold = minStockThreshold;
        this.supplierId = supplierId;
        this.supplierName = "";
        this.supplierPhone = "";
        this.supplierEmail = "";
        this.imageUrl = "";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    @Exclude
    public boolean isLowStock() {
        return currentStock <= minStockThreshold;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getDefaultPrice() { return defaultPrice; }
    public void setDefaultPrice(double defaultPrice) { this.defaultPrice = defaultPrice; }
    public double getWholesaleCost() { return wholesaleCost; }
    public void setWholesaleCost(double wholesaleCost) { this.wholesaleCost = wholesaleCost; }
    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
    public int getMinStockThreshold() { return minStockThreshold; }
    public void setMinStockThreshold(int minStockThreshold) { this.minStockThreshold = minStockThreshold; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    @Nullable
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(@Nullable String supplierName) { this.supplierName = supplierName; }
    @Nullable
    public String getSupplierPhone() { return supplierPhone; }
    public void setSupplierPhone(@Nullable String supplierPhone) { this.supplierPhone = supplierPhone; }
    @Nullable
    public String getSupplierEmail() { return supplierEmail; }
    public void setSupplierEmail(@Nullable String supplierEmail) { this.supplierEmail = supplierEmail; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
