package com.example.barcelonastore.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.repository.ProductRepository;

import java.util.List;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository repository;
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<Product>> lowStockProducts;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        allProducts = repository.getAllProducts();
        lowStockProducts = repository.getLowStockProducts();
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public LiveData<Product> getProductById(long id) {
        return repository.getProductById(id);
    }

    public LiveData<Integer> getProductCount() {
        return repository.getProductCount();
    }

    public LiveData<Integer> getLowStockCount() {
        return repository.getLowStockCount();
    }

    public LiveData<Double> getTotalInventoryValue() {
        return repository.getTotalInventoryValue();
    }

    public void insert(Product product) {
        repository.insert(product);
    }

    public void update(Product product) {
        repository.update(product);
    }

    public void delete(Product product) {
        repository.delete(product);
    }

    public void syncAllWithRemote() {
        repository.syncAllProducts();
    }

    public void restockProduct(long productId, int quantity, String notes) {
        repository.increaseStock(productId, quantity, notes);
    }
}
