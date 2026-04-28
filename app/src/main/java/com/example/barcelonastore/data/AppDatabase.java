package com.example.barcelonastore.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.barcelonastore.data.dao.ProductDao;
import com.example.barcelonastore.data.dao.SaleDao;
import com.example.barcelonastore.data.dao.SaleItemDao;
import com.example.barcelonastore.data.dao.StockMovementDao;
import com.example.barcelonastore.data.dao.SupplierDao;
import com.example.barcelonastore.data.dao.UserDao;
import com.example.barcelonastore.data.dao.NotificationDao;
import com.example.barcelonastore.data.dao.PurchaseOrderDao;
import com.example.barcelonastore.data.entity.Notification;
import com.example.barcelonastore.data.entity.PurchaseOrder;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Sale;
import com.example.barcelonastore.data.entity.SaleItem;
import com.example.barcelonastore.data.entity.StockMovement;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.data.entity.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Product.class, Supplier.class, Sale.class, SaleItem.class, StockMovement.class, User.class, PurchaseOrder.class, Notification.class}, version = 13, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract ProductDao productDao();
    public abstract SupplierDao supplierDao();
    public abstract SaleDao saleDao();
    public abstract SaleItemDao saleItemDao();
    public abstract StockMovementDao stockMovementDao();
    public abstract UserDao userDao();
    public abstract PurchaseOrderDao purchaseOrderDao();
    public abstract NotificationDao notificationDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "barcelon_store_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
