package com.example.barcelonastore.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.adapter.SupplierAdapter;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.databinding.FragmentSuppliersBinding;
import com.example.barcelonastore.viewmodel.SupplierViewModel;

import java.util.List;

public class SuppliersFragment extends Fragment implements SupplierAdapter.OnSupplierClickListener {

    private FragmentSuppliersBinding binding;
    private SupplierViewModel supplierViewModel;
    private SupplierAdapter supplierAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSuppliersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModel();
        setupRecyclerView();
        setupFab();
        observeSuppliers();
    }

    private void setupViewModel() {
        supplierViewModel = new ViewModelProvider(requireActivity()).get(SupplierViewModel.class);
    }

    private void setupRecyclerView() {
        supplierAdapter = new SupplierAdapter(this);
        binding.rvSuppliers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSuppliers.setAdapter(supplierAdapter);
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> showAddSupplierDialog());
    }

    private void observeSuppliers() {
        supplierViewModel.getAllSuppliers().observe(getViewLifecycleOwner(), this::updateSupplierList);
    }

    private void updateSupplierList(List<Supplier> suppliers) {
        if (suppliers == null || suppliers.isEmpty()) {
            binding.rvSuppliers.setVisibility(View.GONE);
            binding.tvEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.rvSuppliers.setVisibility(View.VISIBLE);
            binding.tvEmpty.setVisibility(View.GONE);
            supplierAdapter.submitList(suppliers);
        }
    }

    private void showAddSupplierDialog() {
        SupplierDialogFragment dialog = SupplierDialogFragment.newInstance(null);
        dialog.show(getChildFragmentManager(), "AddSupplierDialog");
    }

    @Override
    public void onEditClick(Supplier supplier) {
        SupplierDialogFragment dialog = SupplierDialogFragment.newInstance(supplier);
        dialog.show(getChildFragmentManager(), "EditSupplierDialog");
    }

    @Override
    public void onDeleteClick(Supplier supplier) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Supplier")
                .setMessage("Are you sure you want to delete \"" + supplier.getName() + "\"? " +
                        "This may affect products associated with this supplier.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    supplierViewModel.delete(supplier);
                    Toast.makeText(requireContext(), "Supplier deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCallClick(Supplier supplier) {
        String phone = supplier.getContactNumber();
        if (phone != null && !phone.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        } else {
            Toast.makeText(requireContext(), "No phone number available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onSmsClick(Supplier supplier) {
        String phone = supplier.getContactNumber();
        if (phone != null && !phone.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + phone));
            intent.putExtra("sms_body", "Hello, regarding our inventory order...");
            startActivity(intent);
        } else {
            Toast.makeText(requireContext(), "No phone number available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEmailClick(Supplier supplier) {
        String email = supplier.getEmail();
        if (email != null && !email.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + email));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Inventory Order Inquiry");
            startActivity(intent);
        } else {
            Toast.makeText(requireContext(), "No email address available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
