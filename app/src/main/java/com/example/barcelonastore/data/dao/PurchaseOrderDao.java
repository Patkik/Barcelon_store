package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.barcelonastore.data.entity.PurchaseOrder;

import java.util.List;

@Dao
public interface PurchaseOrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PurchaseOrder order);

    @Update
    void update(PurchaseOrder order);

    @Query("SELECT * FROM purchase_orders WHERE supplierUsername = :username ORDER BY orderDate DESC")
    LiveData<List<PurchaseOrder>> getOrdersForSupplier(String username);

    @Query("SELECT * FROM purchase_orders ORDER BY orderDate DESC")
    LiveData<List<PurchaseOrder>> getAllOrders();

    @Query("UPDATE purchase_orders SET status = :status WHERE id = :orderId")
    void updateStatus(long orderId, String status);
}
