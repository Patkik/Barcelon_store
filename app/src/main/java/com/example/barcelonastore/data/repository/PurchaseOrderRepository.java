package com.example.barcelonastore.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.PurchaseOrderDao;
import com.example.barcelonastore.data.entity.PurchaseOrder;

import java.util.List;

public class PurchaseOrderRepository {
    private final PurchaseOrderDao purchaseOrderDao;

    public PurchaseOrderRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        purchaseOrderDao = db.purchaseOrderDao();
    }

    public void insert(PurchaseOrder order) {
        AppDatabase.databaseWriteExecutor.execute(() -> purchaseOrderDao.insert(order));
    }

    public void update(PurchaseOrder order) {
        AppDatabase.databaseWriteExecutor.execute(() -> purchaseOrderDao.update(order));
    }

    public void updateStatus(long orderId, String status) {
        AppDatabase.databaseWriteExecutor.execute(() -> purchaseOrderDao.updateStatus(orderId, status));
    }

    public LiveData<List<PurchaseOrder>> getOrdersForSupplier(String username) {
        return purchaseOrderDao.getOrdersForSupplier(username);
    }

    public LiveData<List<PurchaseOrder>> getAllOrders() {
        return purchaseOrderDao.getAllOrders();
    }
}
