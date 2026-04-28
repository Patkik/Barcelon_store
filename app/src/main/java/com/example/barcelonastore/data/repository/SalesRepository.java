package com.example.barcelonastore.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.ProductDao;
import com.example.barcelonastore.data.dao.SaleDao;
import com.example.barcelonastore.data.dao.SaleItemDao;
import com.example.barcelonastore.data.dao.StockMovementDao;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Sale;
import com.example.barcelonastore.data.entity.SaleItem;
import com.example.barcelonastore.data.entity.SaleWithItems;
import com.example.barcelonastore.data.entity.StockMovement;

import java.util.List;

public class SalesRepository {
    private final AppDatabase database;
    private final SaleDao saleDao;
    private final SaleItemDao saleItemDao;
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;

    public interface SaleCallback {
        void onSuccess();
        void onError(String message);
    }

    private final NotificationRepository notificationRepository;

    public SalesRepository(Application application) {
        database = AppDatabase.getDatabase(application);
        saleDao = database.saleDao();
        saleItemDao = database.saleItemDao();
        productDao = database.productDao();
        stockMovementDao = database.stockMovementDao();
        notificationRepository = new NotificationRepository(application);
    }

    public LiveData<List<Sale>> getAllSales() {
        return saleDao.getAllSales();
    }

    public LiveData<List<SaleWithItems>> getAllSalesWithItems() {
        return saleDao.getAllSalesWithItems();
    }

    public LiveData<List<SaleWithItems>> getSalesWithItemsBetweenDates(long startDate, long endDate) {
        return saleDao.getSalesWithItemsBetweenDates(startDate, endDate);
    }

    public LiveData<List<Sale>> getSalesBetweenDates(long startDate, long endDate) {
        return saleDao.getSalesBetweenDates(startDate, endDate);
    }

    public LiveData<Double> getTotalSales() {
        return saleDao.getTotalSales();
    }

    public LiveData<Double> getTotalSalesBetweenDates(long startDate, long endDate) {
        return saleDao.getTotalSalesBetweenDates(startDate, endDate);
    }

    public LiveData<Integer> getSaleCount() {
        return saleDao.getSaleCount();
    }

    public LiveData<Integer> getSaleCountBetweenDates(long startDate, long endDate) {
        return saleDao.getSaleCountBetweenDates(startDate, endDate);
    }

    public LiveData<List<SaleItemDao.ProductSalesCount>> getTopSellingProducts() {
        return saleItemDao.getTopSellingProducts();
    }

    public void processSale(Sale sale, List<SaleItem> items, SaleCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    // First, validate all stock levels
                    for (SaleItem item : items) {
                        Product product = productDao.getProductByIdSync(item.getProductId());
                        if (product == null) {
                            throw new RuntimeException("Product not found: " + item.getProductId());
                        }
                        if (product.getCurrentStock() < item.getQuantity()) {
                            throw new RuntimeException("Insufficient stock for " + product.getName() + 
                                ". Available: " + product.getCurrentStock() + ", Requested: " + item.getQuantity());
                        }
                    }
                    
                    // Insert sale and get ID
                    long saleId = saleDao.insert(sale);
                    long timestamp = System.currentTimeMillis();
                    
                    // Notify about new sale
                    notificationRepository.addNotification("New Sale", "Sale #" + saleId + " for " + String.format("%.2f", sale.getTotalAmount()) + " PHP has been recorded.");
                    
                    // Insert sale items and update stock atomically
                    for (SaleItem item : items) {
                        item.setSaleId(saleId);
                        saleItemDao.insert(item);
                        
                        // Decrease stock with validation
                        int rowsAffected = productDao.decreaseStockSafe(item.getProductId(), item.getQuantity(), timestamp);
                        if (rowsAffected == 0) {
                            throw new RuntimeException("Failed to update stock - concurrent modification detected");
                        }
                        
                        // Record stock movement
                        String notes = "Sale #" + saleId + " - " + item.getQuantity() + " units";
                        stockMovementDao.insert(new StockMovement(item.getProductId(), StockMovement.MovementType.SALE_DEDUCTION, -item.getQuantity(), notes));
                    }
                });
                
                if (callback != null) {
                    callback.onSuccess();
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }
    
    // Legacy method for backward compatibility
    public void processSale(Sale sale, List<SaleItem> items) {
        processSale(sale, items, null);
    }
}
