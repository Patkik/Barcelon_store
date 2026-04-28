package com.example.barcelonastore.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.data.entity.User;
import com.example.barcelonastore.data.repository.SupplierRepository;
import com.example.barcelonastore.data.repository.UserRepository;

import java.util.List;

public class SupplierViewModel extends AndroidViewModel {
    private final SupplierRepository repository;
    private final UserRepository userRepository;
    private final LiveData<List<Supplier>> allSuppliers;

    public SupplierViewModel(@NonNull Application application) {
        super(application);
        repository = new SupplierRepository(application);
        userRepository = new UserRepository(application);
        allSuppliers = repository.getAllSuppliers();
    }

    public LiveData<List<User>> getSupplierAccounts() {
        return userRepository.getUsersByRole("Supplier");
    }

    public LiveData<List<Supplier>> getAllSuppliers() {
        return allSuppliers;
    }

    public LiveData<Supplier> getSupplierById(long id) {
        return repository.getSupplierById(id);
    }

    public LiveData<Integer> getSupplierCount() {
        return repository.getSupplierCount();
    }

    public void insert(Supplier supplier) {
        repository.insert(supplier);
    }

    public void update(Supplier supplier) {
        repository.update(supplier);
    }

    public void delete(Supplier supplier) {
        repository.delete(supplier);
    }
}
