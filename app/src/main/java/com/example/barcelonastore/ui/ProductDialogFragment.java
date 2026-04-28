package com.example.barcelonastore.ui;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.databinding.DialogProductBinding;
import com.example.barcelonastore.viewmodel.ProductViewModel;
import com.example.barcelonastore.viewmodel.SupplierViewModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductDialogFragment extends DialogFragment {

    private static final String ARG_PRODUCT_ID = "productId";
    private static final String ARG_PRODUCT_NAME = "productName";
    private static final String ARG_PRODUCT_DESCRIPTION = "productDescription";
    private static final String ARG_PRODUCT_PRICE = "productPrice";
    private static final String ARG_PRODUCT_WHOLESALE = "productWholesale";
    private static final String ARG_PRODUCT_STOCK = "productStock";
    private static final String ARG_PRODUCT_MIN_THRESHOLD = "productMinThreshold";
    private static final String ARG_PRODUCT_SUPPLIER_ID = "productSupplierId";
    private static final String ARG_PRODUCT_IMAGE_URL = "productImageUrl";
    private static final String ARG_PRODUCT_CREATED_AT = "productCreatedAt";
    
    private DialogProductBinding binding;
    private ProductViewModel productViewModel;
    private SupplierViewModel supplierViewModel;
    private FirebaseFirestore firestore;
    
    private long existingProductId = -1;
    private String existingProductName;
    private String existingProductDescription;
    private double existingProductPrice;
    private double existingProductWholesale;
    private int existingProductStock;
    private int existingProductMinThreshold;
    private String existingProductImageUrl;
    private String currentImageUrl;
    private Uri selectedImageUri;
    private Long existingProductSupplierId;
    private long existingCreatedAt;
    private boolean isEditing = false;
    
    private List<com.example.barcelonastore.data.entity.User> supplierAccountList = new ArrayList<>();
    private com.example.barcelonastore.data.entity.User selectedSupplierAccount = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    uploadImageToCloudinary(selectedImageUri);
                }
            }
    );

    public static ProductDialogFragment newInstance(@Nullable Product product) {
        ProductDialogFragment fragment = new ProductDialogFragment();
        Bundle args = new Bundle();
        if (product != null) {
            args.putLong(ARG_PRODUCT_ID, product.getId());
            args.putString(ARG_PRODUCT_NAME, product.getName());
            args.putString(ARG_PRODUCT_DESCRIPTION, product.getDescription());
            args.putDouble(ARG_PRODUCT_PRICE, product.getDefaultPrice());
            args.putDouble(ARG_PRODUCT_WHOLESALE, product.getWholesaleCost());
            args.putInt(ARG_PRODUCT_STOCK, product.getCurrentStock());
            args.putInt(ARG_PRODUCT_MIN_THRESHOLD, product.getMinStockThreshold());
            args.putLong(ARG_PRODUCT_CREATED_AT, product.getCreatedAt());
            args.putString(ARG_PRODUCT_IMAGE_URL, product.getImageUrl());
            if (product.getSupplierId() != null) {
                args.putLong(ARG_PRODUCT_SUPPLIER_ID, product.getSupplierId());
            }
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firestore = FirebaseFirestore.getInstance();
        
        if (getArguments() != null && getArguments().containsKey(ARG_PRODUCT_ID)) {
            isEditing = true;
            existingProductId = getArguments().getLong(ARG_PRODUCT_ID);
            existingProductName = getArguments().getString(ARG_PRODUCT_NAME);
            existingProductDescription = getArguments().getString(ARG_PRODUCT_DESCRIPTION);
            existingProductPrice = getArguments().getDouble(ARG_PRODUCT_PRICE);
            existingProductWholesale = getArguments().getDouble(ARG_PRODUCT_WHOLESALE);
            existingProductStock = getArguments().getInt(ARG_PRODUCT_STOCK);
            existingProductMinThreshold = getArguments().getInt(ARG_PRODUCT_MIN_THRESHOLD);
            existingProductImageUrl = getArguments().getString(ARG_PRODUCT_IMAGE_URL);
            currentImageUrl = existingProductImageUrl;
            existingCreatedAt = getArguments().getLong(ARG_PRODUCT_CREATED_AT, System.currentTimeMillis());
            if (getArguments().containsKey(ARG_PRODUCT_SUPPLIER_ID)) {
                existingProductSupplierId = getArguments().getLong(ARG_PRODUCT_SUPPLIER_ID);
            }
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogProductBinding.inflate(LayoutInflater.from(requireContext()));
        
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        supplierViewModel = new ViewModelProvider(requireActivity()).get(SupplierViewModel.class);
        
        setupSupplierDropdown();
        
        if (isEditing) {
            populateForm();
        }

        binding.btnUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        String title = isEditing ? 
                getString(R.string.edit_product) : getString(R.string.add_product);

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

    private void setupSupplierDropdown() {
        supplierViewModel.getSupplierAccounts().observe(this, supplierAccounts -> {
            if (supplierAccounts != null) {
                // Filter out duplicates based on Full Name and Company Name to avoid identical display names
                Map<String, com.example.barcelonastore.data.entity.User> uniqueSuppliers = new java.util.LinkedHashMap<>();
                for (com.example.barcelonastore.data.entity.User u : supplierAccounts) {
                    String key = (u.getFullName() + "|" + u.getCompanyName()).toLowerCase().trim();
                    if (!uniqueSuppliers.containsKey(key)) {
                        uniqueSuppliers.put(key, u);
                    }
                }
                
                supplierAccountList = new ArrayList<>(uniqueSuppliers.values());
                List<String> displayNames = new ArrayList<>();
                displayNames.add("No Supplier");
                for (com.example.barcelonastore.data.entity.User u : supplierAccountList) {
                    displayNames.add(u.getFullName() + " (" + u.getCompanyName() + ")");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(),
                        R.layout.list_item_dropdown,
                        displayNames
                );
                binding.actSupplier.setAdapter(adapter);

                // Set selected supplier if editing
                if (isEditing && existingProductSupplierId != null) {
                    for (com.example.barcelonastore.data.entity.User u : supplierAccountList) {
                        if (u.getId() == existingProductSupplierId) {
                            binding.actSupplier.setText(u.getFullName() + " (" + u.getCompanyName() + ")", false);
                            selectedSupplierAccount = u;
                            break;
                        }
                    }
                }
            }
        });

        binding.actSupplier.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                selectedSupplierAccount = null;
            } else {
                selectedSupplierAccount = supplierAccountList.get(position - 1);
            }
        });
    }

    private void populateForm() {
        binding.etName.setText(existingProductName);
        binding.etDescription.setText(existingProductDescription);
        binding.etPrice.setText(String.valueOf(existingProductPrice));
        binding.etWholesale.setText(String.valueOf(existingProductWholesale));
        binding.etStock.setText(String.valueOf(existingProductStock));
        binding.etMinThreshold.setText(String.valueOf(existingProductMinThreshold));

        if (existingProductImageUrl != null && !existingProductImageUrl.isEmpty()) {
            Glide.with(this).load(existingProductImageUrl).into(binding.ivProductPreview);
        }
    }

    private void uploadImageToCloudinary(Uri imageUri) {
        binding.pbUpload.setVisibility(View.VISIBLE);
        binding.btnUploadImage.setEnabled(false);

        MediaManager.get().upload(imageUri)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {}

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, java.util.Map resultData) {
                        binding.pbUpload.setVisibility(View.GONE);
                        binding.btnUploadImage.setEnabled(true);
                        currentImageUrl = (String) resultData.get("secure_url");
                        
                        Glide.with(ProductDialogFragment.this)
                                .load(currentImageUrl)
                                .into(binding.ivProductPreview);
                        
                        Toast.makeText(requireContext(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        binding.pbUpload.setVisibility(View.GONE);
                        binding.btnUploadImage.setEnabled(true);
                        Toast.makeText(requireContext(), "Upload failed: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    private boolean validateAndSave() {
        String name = binding.etName.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();
        String wholesaleStr = binding.etWholesale.getText().toString().trim();
        String stockStr = binding.etStock.getText().toString().trim();
        String thresholdStr = binding.etMinThreshold.getText().toString().trim();
        
        // Clear previous errors
        binding.tilName.setError(null);
        binding.tilPrice.setError(null);
        binding.tilWholesale.setError(null);
        binding.tilStock.setError(null);
        binding.tilMinThreshold.setError(null);
        
        boolean valid = true;
        
        if (name.isEmpty()) {
            binding.tilName.setError("Name is required");
            valid = false;
        }
        
        double price = 0;
        if (priceStr.isEmpty()) {
            binding.tilPrice.setError("Price is required");
            valid = false;
        } else {
            try {
                price = Double.parseDouble(priceStr);
                if (price < 0) {
                    binding.tilPrice.setError("Price must be positive");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                binding.tilPrice.setError("Invalid price");
                valid = false;
            }
        }

        double wholesale = 0;
        if (!wholesaleStr.isEmpty()) {
            try {
                wholesale = Double.parseDouble(wholesaleStr);
                if (wholesale < 0) {
                    binding.tilWholesale.setError("Wholesale cost must be positive");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                binding.tilWholesale.setError("Invalid wholesale cost");
                valid = false;
            }
        }
        
        int stock = 0;
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    binding.tilStock.setError("Stock must be positive");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                binding.tilStock.setError("Invalid stock value");
                valid = false;
            }
        }
        
        int threshold = 10;
        if (!thresholdStr.isEmpty()) {
            try {
                threshold = Integer.parseInt(thresholdStr);
                if (threshold < 0) {
                    binding.tilMinThreshold.setError("Threshold must be positive");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                binding.tilMinThreshold.setError("Invalid threshold");
                valid = false;
            }
        }
        
        if (!valid) return false;

        if (stock <= threshold && selectedSupplierAccount != null) {
            sendRealTimeAlertToSupplier(selectedSupplierAccount, name, stock);
        }

        Long supplierId = selectedSupplierAccount != null ? (long) selectedSupplierAccount.getId() : null;

        Product product = new Product(name, description, price, wholesale, stock, threshold, supplierId);

        // Use details from selected supplier if one is picked
        if (selectedSupplierAccount != null) {
            product.setSupplierName(selectedSupplierAccount.getCompanyName());
            product.setSupplierPhone(""); // User entity doesn't have phone, could be added or fetched from profile if needed
            product.setSupplierEmail(selectedSupplierAccount.getUsername()); // Assuming username is email or unique identifier
        }
        
        product.setImageUrl(currentImageUrl != null ? currentImageUrl : "");
        
        try {
            if (isEditing) {
                product.setId(existingProductId);
                product.setCreatedAt(existingCreatedAt);
                product.setUpdatedAt(System.currentTimeMillis());
                productViewModel.update(product);
            } else {
                productViewModel.insert(product);
            }
        } catch (Exception e) {
            android.widget.Toast.makeText(requireContext(), "Error saving product: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }

    private void sendRealTimeAlertToSupplier(com.example.barcelonastore.data.entity.User supplier, String productName, int stock) {
        Map<String, Object> message = new HashMap<>();
        message.put("senderId", "SYSTEM_ALERT");
        message.put("receiverId", supplier.getUid()); // Use Firebase UID
        message.put("messageText", "Messenger Alert: The product '" + productName + "' is running low. Current stock: " + stock + ".");
        message.put("timestamp", com.google.firebase.Timestamp.now());
        message.put("isRead", false);
        message.put("type", "STOCK_WARNING");
        message.put("productName", productName);

        firestore.collection("messages")
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    // Success, message sent to Firestore
                })
                .addOnFailureListener(e -> {
                    // Error occurred while sending message
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
