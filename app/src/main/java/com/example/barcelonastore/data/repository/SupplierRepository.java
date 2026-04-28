package com.example.barcelonastore.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.SupplierDao;
import com.example.barcelonastore.data.entity.Supplier;

import java.util.List;

public class SupplierRepository {
    private final SupplierDao supplierDao;
    private final LiveData<List<Supplier>> allSuppliers;

    public SupplierRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        supplierDao = db.supplierDao();
        allSuppliers = supplierDao.getAllSuppliers();
    }

    public LiveData<List<Supplier>> getAllSuppliers() {
        return allSuppliers;
    }

    public LiveData<Supplier> getSupplierById(long id) {
        return supplierDao.getSupplierById(id);
    }

    public Supplier getSupplierByIdSync(long id) {
        return supplierDao.getSupplierByIdSync(id);
    }

    public LiveData<Integer> getSupplierCount() {
        return supplierDao.getSupplierCount();
    }

    public void insert(Supplier supplier) {
        AppDatabase.databaseWriteExecutor.execute(() -> supplierDao.insert(supplier));
    }

    public void update(Supplier supplier) {
        AppDatabase.databaseWriteExecutor.execute(() -> supplierDao.update(supplier));
    }

    public void delete(Supplier supplier) {
        AppDatabase.databaseWriteExecutor.execute(() -> supplierDao.delete(supplier));
    }
}
