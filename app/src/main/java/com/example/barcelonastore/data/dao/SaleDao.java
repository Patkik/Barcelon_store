package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.barcelonastore.data.entity.Sale;
import com.example.barcelonastore.data.entity.SaleWithItems;

import java.util.List;

@Dao
public interface SaleDao {
    @Insert
    long insert(Sale sale);

    @Query("SELECT * FROM sales ORDER BY saleDate DESC")
    LiveData<List<Sale>> getAllSales();

    @androidx.room.Transaction
    @Query("SELECT * FROM sales ORDER BY saleDate DESC")
    LiveData<List<SaleWithItems>> getAllSalesWithItems();

    @androidx.room.Transaction
    @Query("SELECT * FROM sales WHERE saleDate >= :startDate AND saleDate <= :endDate ORDER BY saleDate DESC")
    LiveData<List<SaleWithItems>> getSalesWithItemsBetweenDates(long startDate, long endDate);

    @Query("SELECT * FROM sales WHERE saleDate >= :startDate AND saleDate <= :endDate ORDER BY saleDate DESC")
    LiveData<List<Sale>> getSalesBetweenDates(long startDate, long endDate);

    @Query("SELECT SUM(totalAmount) FROM sales")
    LiveData<Double> getTotalSales();

    @Query("SELECT SUM(totalAmount) FROM sales WHERE saleDate >= :startDate AND saleDate <= :endDate")
    LiveData<Double> getTotalSalesBetweenDates(long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM sales")
    LiveData<Integer> getSaleCount();

    @Query("SELECT COUNT(*) FROM sales WHERE saleDate >= :startDate AND saleDate <= :endDate")
    LiveData<Integer> getSaleCountBetweenDates(long startDate, long endDate);
}
