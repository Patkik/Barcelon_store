package com.example.barcelonastore.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "stock_movements",
        foreignKeys = @ForeignKey(entity = Product.class, parentColumns = "id", childColumns = "productId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("productId")})
public class StockMovement {
    public enum MovementType {
        SALE_DEDUCTION,
        RESTOCK,
        ADJUSTMENT
    }

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long productId;
    private String movementType;
    private int quantity;
    private String notes;
    private long createdAt;

    // Required empty constructor for Room
    public StockMovement() {
    }

    @Ignore
    public StockMovement(long productId, MovementType type, int quantity, String notes) {
        this.productId = productId;
        this.movementType = type.name();
        this.quantity = quantity;
        this.notes = notes;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
