package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.barcelonastore.data.entity.SaleItem;

import java.util.List;

@Dao
public interface SaleItemDao {
    @Insert
    void insert(SaleItem saleItem);

    @Insert
    void insertAll(List<SaleItem> saleItems);

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    LiveData<List<SaleItem>> getSaleItemsBySaleId(long saleId);

    @Query("SELECT productId, SUM(quantity) as totalQty FROM sale_items GROUP BY productId ORDER BY totalQty DESC LIMIT 10")
    LiveData<List<ProductSalesCount>> getTopSellingProducts();

    static class ProductSalesCount {
        public long productId;
        public int totalQty;
    }
}
