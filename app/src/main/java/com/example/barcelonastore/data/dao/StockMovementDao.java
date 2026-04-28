package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.barcelonastore.data.entity.StockMovement;

import java.util.List;

@Dao
public interface StockMovementDao {
    @Insert
    void insert(StockMovement movement);

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC")
    LiveData<List<StockMovement>> getMovementsByProduct(long productId);

    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC LIMIT 50")
    LiveData<List<StockMovement>> getRecentMovements();
}
