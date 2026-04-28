package com.example.barcelonastore.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.ProductDao;
import com.example.barcelonastore.data.dao.StockMovementDao;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.StockMovement;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

import androidx.annotation.NonNull;

public class ProductRepository {
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<Product>> lowStockProducts;
    private final DatabaseReference firebaseProductRef;

    private final NotificationRepository notificationRepository;

    public ProductRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        productDao = db.productDao();
        stockMovementDao = db.stockMovementDao();
        allProducts = productDao.getAllProducts();
        lowStockProducts = productDao.getLowStockProducts();
        firebaseProductRef = FirebaseDatabase.getInstance().getReference("products");
        notificationRepository = new NotificationRepository(application);
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public LiveData<Product> getProductById(long id) {
        return productDao.getProductById(id);
    }

    public Product getProductByIdSync(long id) {
        return productDao.getProductByIdSync(id);
    }

    public LiveData<Integer> getProductCount() {
        return productDao.getProductCount();
    }

    public LiveData<Integer> getLowStockCount() {
        return productDao.getLowStockCount();
    }

    public LiveData<Double> getTotalInventoryValue() {
        return productDao.getTotalInventoryValue();
    }

    public void insert(Product product) {
        // 1. Save to local database first for immediate UI update
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = productDao.insert(product);
            product.setId(id);

            // Notify about new product
            notificationRepository.addNotification("New Product Added", "Product " + product.getName() + " has been added to the inventory.", "Admin");

            // 2. Sync with Firebase
            firebaseProductRef.child(String.valueOf(id)).setValue(product)
                .addOnSuccessListener(aVoid -> android.util.Log.d("FIREBASE_SYNC", "Product synced successfully"))
                .addOnFailureListener(e -> android.util.Log.e("FIREBASE_SYNC", "Failed to sync product: " + e.getMessage()));
        });
    }

    public void update(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            product.setUpdatedAt(System.currentTimeMillis());
            productDao.update(product);

            // Sync update with Firebase
            firebaseProductRef.child(String.valueOf(product.getId())).setValue(product)
                .addOnSuccessListener(aVoid -> android.util.Log.d("FIREBASE_SYNC", "Product update synced"))
                .addOnFailureListener(e -> android.util.Log.e("FIREBASE_SYNC", "Failed to sync update: " + e.getMessage()));
        });
    }

    public void delete(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.delete(product);
            
            // Sync deletion with Firebase
            firebaseProductRef.child(String.valueOf(product.getId())).removeValue();
        });
    }

    public void syncAllProducts() {
        firebaseProductRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Product product = data.getValue(Product.class);
                        if (product != null && product.getName() != null) {
                            productDao.insert(product);
                        }
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                android.util.Log.e("ProductRepository", "Sync failed: " + error.getMessage());
            }
        });
    }

    public void decreaseStock(long productId, int quantity, String notes) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.decreaseStock(productId, quantity, System.currentTimeMillis());
            stockMovementDao.insert(new StockMovement(productId, StockMovement.MovementType.SALE_DEDUCTION, -quantity, notes));
            
            // Check for low stock after decreasing
            Product product = productDao.getProductByIdSync(productId);
            if (product != null && product.getCurrentStock() <= product.getMinStockThreshold()) {
                String receiverId = product.getSupplierId() != null ? String.valueOf(product.getSupplierId()) : "Admin";
                notificationRepository.addNotification(
                    "Low Stock Alert", 
                    "Product " + product.getName() + " is low on stock! Current: " + product.getCurrentStock(),
                    receiverId
                );
            }
        });
    }

    public void increaseStock(long productId, int quantity, String notes) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.increaseStock(productId, quantity, System.currentTimeMillis());
            stockMovementDao.insert(new StockMovement(productId, StockMovement.MovementType.RESTOCK, quantity, notes));
            
            // Notify about restock
            Product product = productDao.getProductByIdSync(productId);
            if (product != null) {
                notificationRepository.addNotification(
                    "Product Restocked", 
                    "Product " + product.getName() + " has been restocked. Added: " + quantity + ". New stock: " + product.getCurrentStock(),
                    "Admin"
                );
            }
        });
    }
}
