package com.example.barcelonastore.network;

import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.data.entity.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    // Products
    @GET("products")
    Call<List<Product>> getAllProducts();

    @POST("products")
    Call<Product> createProduct(@Body Product product);

    @PUT("products/{id}")
    Call<Product> updateProduct(@Path("id") long id, @Body Product product);

    // Suppliers
    @GET("suppliers")
    Call<List<Supplier>> getAllSuppliers();

    @POST("suppliers")
    Call<Supplier> createSupplier(@Body Supplier supplier);

    // Users
    @POST("login")
    Call<User> login(@Body User user);

    @POST("register")
    Call<User> register(@Body User user);
}
