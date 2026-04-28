package com.example.barcelonastore.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.databinding.DialogSupplierBinding;
import com.example.barcelonastore.viewmodel.SupplierViewModel;

public class SupplierDialogFragment extends DialogFragment {

    private static final String ARG_SUPPLIER_ID = "supplierId";
    private static final String ARG_SUPPLIER_NAME = "supplierName";
    private static final String ARG_SUPPLIER_CONTACT = "supplierContact";
    private static final String ARG_SUPPLIER_EMAIL = "supplierEmail";
    private static final String ARG_SUPPLIER_ADDRESS = "supplierAddress";
    private static final String ARG_SUPPLIER_CREATED_AT = "supplierCreatedAt";
    
    private DialogSupplierBinding binding;
    private SupplierViewModel supplierViewModel;
    
    private long existingSupplierId = -1;
    private String existingSupplierName;
    private String existingSupplierContact;
    private String existingSupplierEmail;
    private String existingSupplierAddress;
    private long existingCreatedAt;
    private boolean isEditing = false;

    public static SupplierDialogFragment newInstance(@Nullable Supplier supplier) {
        SupplierDialogFragment fragment = new SupplierDialogFragment();
        Bundle args = new Bundle();
        if (supplier != null) {
            args.putLong(ARG_SUPPLIER_ID, supplier.getId());
            args.putString(ARG_SUPPLIER_NAME, supplier.getName());
            args.putString(ARG_SUPPLIER_CONTACT, supplier.getContactNumber());
            args.putString(ARG_SUPPLIER_EMAIL, supplier.getEmail());
            args.putString(ARG_SUPPLIER_ADDRESS, supplier.getAddress());
            args.putLong(ARG_SUPPLIER_CREATED_AT, supplier.getCreatedAt());
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (getArguments() != null && getArguments().containsKey(ARG_SUPPLIER_ID)) {
            isEditing = true;
            existingSupplierId = getArguments().getLong(ARG_SUPPLIER_ID);
            existingSupplierName = getArguments().getString(ARG_SUPPLIER_NAME);
            existingSupplierContact = getArguments().getString(ARG_SUPPLIER_CONTACT);
            existingSupplierEmail = getArguments().getString(ARG_SUPPLIER_EMAIL);
            existingSupplierAddress = getArguments().getString(ARG_SUPPLIER_ADDRESS);
            existingCreatedAt = getArguments().getLong(ARG_SUPPLIER_CREATED_AT, System.currentTimeMillis());
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogSupplierBinding.inflate(LayoutInflater.from(requireContext()));
        
        supplierViewModel = new ViewModelProvider(requireActivity()).get(SupplierViewModel.class);
        
        if (isEditing) {
            populateForm();
        }

        String title = isEditing ? 
                getString(R.string.edit_supplier) : getString(R.string.add_supplier);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.save, null)  // Set to null - we'll handle in onShow
                .setNegativeButton(R.string.cancel, (d, w) -> dismiss());
        
        AlertDialog dialog = builder.create();
        
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (validateAndSave()) {
                    dismiss();
                }
            });
        });
        
        return dialog;
    }

    private void populateForm() {
        binding.etName.setText(existingSupplierName);
        binding.etContact.setText(existingSupplierContact);
        binding.etEmail.setText(existingSupplierEmail);
        binding.etAddress.setText(existingSupplierAddress);
    }

    private boolean validateAndSave() {
        String name = binding.etName.getText().toString().trim();
        String contact = binding.etContact.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String address = binding.etAddress.getText().toString().trim();
        
        // Clear previous errors
        binding.tilName.setError(null);
        
        boolean valid = true;

        if (name.isEmpty()) {
            binding.tilName.setError("Name is required");
            valid = false;
        }
        
        if (!valid) return false;

        Supplier supplier = new Supplier(name, contact, email, address);

        if (isEditing) {
            supplier.setId(existingSupplierId);
            supplier.setCreatedAt(existingCreatedAt);
            supplierViewModel.update(supplier);
        } else {
            supplierViewModel.insert(supplier);
        }
        
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
