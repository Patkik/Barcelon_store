package com.example.barcelonastore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.adapter.ProductAdapter;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.databinding.FragmentProductsBinding;
import com.example.barcelonastore.viewmodel.ProductViewModel;
import com.example.barcelonastore.viewmodel.SupplierViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProductsFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private FragmentProductsBinding binding;
    private ProductViewModel productViewModel;
    private SupplierViewModel supplierViewModel;
    private ProductAdapter productAdapter;
    private List<Product> allProducts = new ArrayList<>();
    private boolean isAdmin = false;
    private boolean hasSuppliers = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        checkUserRole();
        setupViewModels();
        setupRecyclerView();
        setupSearch();
        setupFab();
        observeProducts();
        observeSuppliers();
    }

    private void checkUserRole() {
        android.content.SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String role = sharedPref.getString("role", "Cashier");
        isAdmin = "Admin".equalsIgnoreCase(role);
    }

    private void setupViewModels() {
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        supplierViewModel = new ViewModelProvider(requireActivity()).get(SupplierViewModel.class);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filterProducts(String query) {
        if (query.isEmpty()) {
            updateProductList(allProducts);
        } else {
            List<Product> filteredList = new ArrayList<>();
            for (Product product : allProducts) {
                if (product.getName().toLowerCase().contains(query.toLowerCase()) ||
                    (product.getDescription() != null && product.getDescription().toLowerCase().contains(query.toLowerCase()))) {
                    filteredList.add(product);
                }
            }
            updateProductList(filteredList);
        }
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(this);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(productAdapter);
    }

    private void setupFab() {
        if (isAdmin) {
            binding.fabAdd.setVisibility(View.VISIBLE);
            binding.fabAdd.setOnClickListener(v -> {
                showAddProductDialog();
            });
        } else {
            binding.fabAdd.setVisibility(View.GONE);
        }
    }

    private void observeProducts() {
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            this.allProducts = products;
            updateProductList(products);
        });
    }

    private void observeSuppliers() {
        supplierViewModel.getAllSuppliers().observe(getViewLifecycleOwner(), suppliers -> {
            hasSuppliers = suppliers != null && !suppliers.isEmpty();
        });
    }

    private void updateProductList(List<Product> products) {
        if (products == null || products.isEmpty()) {
            binding.rvProducts.setVisibility(View.GONE);
            binding.tvEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.rvProducts.setVisibility(View.VISIBLE);
            binding.tvEmpty.setVisibility(View.GONE);
            productAdapter.submitList(products);
        }
    }

    private void showAddProductDialog() {
        ProductDialogFragment dialog = ProductDialogFragment.newInstance(null);
        dialog.show(getChildFragmentManager(), "AddProductDialog");
    }

    @Override
    public void onEditClick(Product product) {
        ProductDialogFragment dialog = ProductDialogFragment.newInstance(product);
        dialog.show(getChildFragmentManager(), "EditProductDialog");
    }

    @Override
    public void onRestockClick(Product product) {
        RestockDialogFragment dialog = RestockDialogFragment.newInstance(
                product.getId(),
                product.getName(),
                product.getCurrentStock()
        );
        dialog.show(getChildFragmentManager(), "RestockDialog");
    }

    @Override
    public void onDeleteClick(Product product) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete \"" + product.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    productViewModel.delete(product);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
