package com.example.barcelonastore.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.barcelonastore.R;
import com.example.barcelonastore.databinding.DialogRestockBinding;
import com.example.barcelonastore.viewmodel.ProductViewModel;

public class RestockDialogFragment extends DialogFragment {

    private static final String ARG_PRODUCT_ID = "productId";
    private static final String ARG_PRODUCT_NAME = "productName";
    private static final String ARG_CURRENT_STOCK = "currentStock";

    private DialogRestockBinding binding;
    private ProductViewModel productViewModel;
    private long productId;
    private String productName;
    private int currentStock;

    public static RestockDialogFragment newInstance(long productId, String productName, int currentStock) {
        RestockDialogFragment fragment = new RestockDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_PRODUCT_ID, productId);
        args.putString(ARG_PRODUCT_NAME, productName);
        args.putInt(ARG_CURRENT_STOCK, currentStock);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (getArguments() != null) {
            productId = getArguments().getLong(ARG_PRODUCT_ID);
            productName = getArguments().getString(ARG_PRODUCT_NAME);
            currentStock = getArguments().getInt(ARG_CURRENT_STOCK);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogRestockBinding.inflate(LayoutInflater.from(requireContext()));
        
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        
        // Display current stock info
        binding.tvProductName.setText(productName);
        binding.tvCurrentStock.setText(getString(R.string.stock_format, currentStock));

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.restock)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.confirm, null)  // Set to null - we'll handle in onShow
                .setNegativeButton(R.string.cancel, (d, w) -> dismiss());
        
        AlertDialog dialog = builder.create();
        
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (validateAndProcess()) {
                    dismiss();
                }
            });
        });
        
        return dialog;
    }

    private boolean validateAndProcess() {
        String quantityStr = binding.etQuantity.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        if (quantityStr.isEmpty()) {
            Toast.makeText(requireContext(), "Enter quantity", Toast.LENGTH_SHORT).show();
            return false;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid quantity", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (quantity <= 0) {
            Toast.makeText(requireContext(), "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Process restock
        productViewModel.restockProduct(productId, quantity, notes.isEmpty() ? "Manual restock" : notes);
        
        Toast.makeText(requireContext(), 
                "Restocked " + quantity + " units of " + productName, 
                Toast.LENGTH_SHORT).show();
        
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
