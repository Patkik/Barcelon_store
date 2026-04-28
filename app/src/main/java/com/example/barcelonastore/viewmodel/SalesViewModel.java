package com.example.barcelonastore.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.barcelonastore.data.dao.SaleItemDao;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Sale;
import com.example.barcelonastore.data.entity.SaleItem;
import com.example.barcelonastore.data.entity.SaleWithItems;
import com.example.barcelonastore.data.repository.ProductRepository;
import com.example.barcelonastore.data.repository.SalesRepository;

import java.util.ArrayList;
import java.util.List;

public class SalesViewModel extends AndroidViewModel {
    private final SalesRepository salesRepository;
    private final ProductRepository productRepository;
    
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> cartTotal = new MutableLiveData<>(0.0);

    public static class CartItem {
        private Product product;
        private int quantity;
        private double adjustedPrice;

        public CartItem(Product product, int quantity, double adjustedPrice) {
            this.product = product;
            this.quantity = quantity;
            this.adjustedPrice = adjustedPrice;
        }

        public Product getProduct() {
            return product;
        }

        public void setProduct(Product product) {
            this.product = product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getAdjustedPrice() {
            return adjustedPrice;
        }

        public void setAdjustedPrice(double adjustedPrice) {
            this.adjustedPrice = adjustedPrice;
        }

        public double getSubtotal() {
            return quantity * adjustedPrice;
        }
    }

    public SalesViewModel(@NonNull Application application) {
        super(application);
        salesRepository = new SalesRepository(application);
        productRepository = new ProductRepository(application);
    }

    public LiveData<List<Product>> getAllProducts() {
        return productRepository.getAllProducts();
    }

    public LiveData<List<Sale>> getAllSales() {
        return salesRepository.getAllSales();
    }

    public LiveData<List<SaleWithItems>> getAllSalesWithItems() {
        return salesRepository.getAllSalesWithItems();
    }

    public LiveData<List<SaleWithItems>> getSalesWithItemsBetweenDates(long startDate, long endDate) {
        return salesRepository.getSalesWithItemsBetweenDates(startDate, endDate);
    }

    public LiveData<Double> getTotalSales() {
        return salesRepository.getTotalSales();
    }

    public LiveData<Integer> getSaleCount() {
        return salesRepository.getSaleCount();
    }

    public LiveData<List<SaleItemDao.ProductSalesCount>> getTopSellingProducts() {
        return salesRepository.getTopSellingProducts();
    }

    public LiveData<Integer> getSaleCountForPeriod(long startDate, long endDate) {
        return salesRepository.getSaleCountBetweenDates(startDate, endDate);
    }

    public LiveData<Double> getTotalSalesForPeriod(long startDate, long endDate) {
        return salesRepository.getTotalSalesBetweenDates(startDate, endDate);
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Double> getCartTotal() {
        return cartTotal;
    }

    public void addToCart(Product product, int quantity, double adjustedPrice) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart == null) currentCart = new ArrayList<>();
        
        // Check if product already in cart
        boolean found = false;
        for (CartItem item : currentCart) {
            if (item.product.getId() == product.getId()) {
                item.quantity += quantity;
                item.adjustedPrice = adjustedPrice;
                found = true;
                break;
            }
        }
        
        if (!found) {
            currentCart.add(new CartItem(product, quantity, adjustedPrice));
        }
        
        cartItems.setValue(currentCart);
        updateCartTotal();
    }

    public void updateCartItem(int position, int quantity, double adjustedPrice) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart != null && position < currentCart.size()) {
            if (quantity <= 0) {
                currentCart.remove(position);
            } else {
                CartItem item = currentCart.get(position);
                item.quantity = quantity;
                item.adjustedPrice = adjustedPrice;
            }
            cartItems.setValue(currentCart);
            updateCartTotal();
        }
    }

    public void removeFromCart(CartItem item) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart != null) {
            currentCart.removeIf(cartItem -> 
                cartItem.getProduct().getId() == item.getProduct().getId());
            cartItems.setValue(currentCart);
            updateCartTotal();
        }
    }

    public void removeFromCart(int position) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart != null && position < currentCart.size()) {
            currentCart.remove(position);
            cartItems.setValue(currentCart);
            updateCartTotal();
        }
    }

    public void clearCart() {
        cartItems.setValue(new ArrayList<>());
        cartTotal.setValue(0.0);
    }

    private void updateCartTotal() {
        List<CartItem> currentCart = cartItems.getValue();
        double total = 0;
        if (currentCart != null) {
            for (CartItem item : currentCart) {
                total += item.getSubtotal();
            }
        }
        cartTotal.setValue(total);
    }

    public void processSale(SalesRepository.SaleCallback callback) {
        List<CartItem> currentCart = cartItems.getValue();
        Double total = cartTotal.getValue();
        
        if (currentCart == null || currentCart.isEmpty() || total == null) {
            if (callback != null) callback.onError("Cart is empty");
            return;
        }
        
        Sale sale = new Sale(total);
        List<SaleItem> saleItems = new ArrayList<>();
        
        for (CartItem cartItem : currentCart) {
            SaleItem saleItem = new SaleItem(0, cartItem.product.getId(), cartItem.quantity, cartItem.adjustedPrice);
            saleItems.add(saleItem);
        }
        
        salesRepository.processSale(sale, saleItems, new SalesRepository.SaleCallback() {
            @Override
            public void onSuccess() {
                clearCart();
                if (callback != null) callback.onSuccess();
            }
            
            @Override
            public void onError(String message) {
                if (callback != null) callback.onError(message);
            }
        });
    }

    // Keep the no-arg version for backward compatibility
    public void processSale() {
        processSale(null);
    }
}
