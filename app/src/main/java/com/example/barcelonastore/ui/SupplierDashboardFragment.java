package com.example.barcelonastore.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.R;
import com.example.barcelonastore.adapter.PurchaseOrderAdapter;
import com.example.barcelonastore.data.entity.PurchaseOrder;
import com.example.barcelonastore.data.repository.PurchaseOrderRepository;
import com.example.barcelonastore.databinding.FragmentSupplierDashboardBinding;

import java.util.List;

public class SupplierDashboardFragment extends Fragment implements PurchaseOrderAdapter.OnOrderClickListener {

    private FragmentSupplierDashboardBinding binding;
    private PurchaseOrderRepository repository;
    private PurchaseOrderAdapter adapter;
    private String username;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new PurchaseOrderRepository(requireActivity().getApplication());
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        username = sharedPref.getString("username", "");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSupplierDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadOrders();
        setupClickListeners();

        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String fullName = sharedPref.getString("full_name", "Supplier");
        binding.tvSupplierGreeting.setText("Welcome, " + fullName);
    }

    private void setupRecyclerView() {
        adapter = new PurchaseOrderAdapter(this);
        binding.rvSupplierOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSupplierOrders.setAdapter(adapter);
    }

    private void loadOrders() {
        repository.getOrdersForSupplier(username).observe(getViewLifecycleOwner(), orders -> {
            if (orders == null || orders.isEmpty()) {
                binding.rvSupplierOrders.setVisibility(View.GONE);
                binding.tvNoOrders.setVisibility(View.VISIBLE);
            } else {
                binding.rvSupplierOrders.setVisibility(View.VISIBLE);
                binding.tvNoOrders.setVisibility(View.GONE);
                adapter.submitList(orders);
            }
        });
    }

    private void setupClickListeners() {
        binding.cardOrders.setOnClickListener(v -> {
            // Can be used to filter or scroll to orders
            Toast.makeText(getContext(), "Viewing all orders", Toast.LENGTH_SHORT).show();
        });

        binding.cardStatus.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Quick Status Update: Select an order below", Toast.LENGTH_SHORT).show();
        });

        binding.cardNotifications.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.notificationsFragment);
        });

        binding.cardProfile.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.profileFragment);
        });
    }

    @Override
    public void onUpdateStatusClick(PurchaseOrder order) {
        String[] statuses = {"Pending", "Confirmed", "Shipped", "Delivered"};
        
        new AlertDialog.Builder(requireContext())
                .setTitle("Update Order Status")
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    repository.updateStatus(order.getId(), newStatus);
                    Toast.makeText(getContext(), "Order updated to " + newStatus, Toast.LENGTH_SHORT).show();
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
