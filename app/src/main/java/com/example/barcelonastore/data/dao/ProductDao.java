package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import androidx.room.OnConflictStrategy;

import com.example.barcelonastore.data.entity.Product;

import java.util.List;

@Dao
public interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    @Query("SELECT * FROM products ORDER BY name ASC")
    LiveData<List<Product>> getAllProducts();

    @Query("SELECT * FROM products WHERE id = :id")
    LiveData<Product> getProductById(long id);

    @Query("SELECT * FROM products WHERE id = :id")
    Product getProductByIdSync(long id);

    @Query("SELECT * FROM products WHERE currentStock <= minStockThreshold ORDER BY currentStock ASC")
    LiveData<List<Product>> getLowStockProducts();

    @Query("SELECT COUNT(*) FROM products")
    LiveData<Integer> getProductCount();

    @Query("SELECT COUNT(*) FROM products WHERE currentStock <= minStockThreshold")
    LiveData<Integer> getLowStockCount();

    @Query("SELECT SUM(currentStock * defaultPrice) FROM products")
    LiveData<Double> getTotalInventoryValue();

    @Query("UPDATE products SET currentStock = currentStock - :quantity, updatedAt = :timestamp WHERE id = :productId")
    void decreaseStock(long productId, int quantity, long timestamp);
    
    @Query("UPDATE products SET currentStock = currentStock - :quantity, updatedAt = :timestamp WHERE id = :productId AND currentStock >= :quantity")
    int decreaseStockSafe(long productId, int quantity, long timestamp);

    @Query("UPDATE products SET currentStock = currentStock + :quantity, updatedAt = :timestamp WHERE id = :productId")
    void increaseStock(long productId, int quantity, long timestamp);
    
    @Query("SELECT * FROM products ORDER BY name ASC")
    List<Product> getAllProductsSync();
}
