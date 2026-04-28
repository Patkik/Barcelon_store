package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.barcelonastore.data.entity.Supplier;

import java.util.List;

@Dao
public interface SupplierDao {
    @Insert
    long insert(Supplier supplier);

    @Update
    void update(Supplier supplier);

    @Delete
    void delete(Supplier supplier);

    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    LiveData<List<Supplier>> getAllSuppliers();

    @Query("SELECT * FROM suppliers WHERE id = :id")
    LiveData<Supplier> getSupplierById(long id);

    @Query("SELECT * FROM suppliers WHERE id = :id")
    Supplier getSupplierByIdSync(long id);

    @Query("SELECT COUNT(*) FROM suppliers")
    LiveData<Integer> getSupplierCount();
}
