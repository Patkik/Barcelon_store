package com.example.barcelonastore.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.R;
import com.example.barcelonastore.adapter.CartAdapter;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.repository.SalesRepository;
import com.example.barcelonastore.databinding.FragmentCheckoutBinding;
import com.example.barcelonastore.network.PayMongoService;
import com.example.barcelonastore.util.QRGenerator;
import com.example.barcelonastore.util.QRPhGenerator;
import com.example.barcelonastore.viewmodel.SalesViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@AndroidEntryPoint
public class CheckoutFragment extends Fragment implements CartAdapter.OnCartItemClickListener {

    @Inject
    PayMongoService payMongoService;

    private FragmentCheckoutBinding binding;
    private SalesViewModel salesViewModel;
    private CartAdapter cartAdapter;
    private List<Product> productList = new ArrayList<>();
    private Product selectedProduct = null;
    private final NumberFormat currencyFormat;

    public CheckoutFragment() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        currencyFormat.setCurrency(Currency.getInstance("PHP"));
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModel();
        setupRecyclerView();
        setupProductSelector();
        setupButtons();
        observeData();
    }

    private void setupViewModel() {
        salesViewModel = new ViewModelProvider(requireActivity()).get(SalesViewModel.class);
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter(this);
        binding.rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCart.setAdapter(cartAdapter);
    }

    private void setupProductSelector() {
        // Allow manual editing of price for bargaining
        binding.etPrice.setEnabled(true);
        binding.tilPrice.setHelperText("You can adjust price for bargaining");

        // Setup AutoCompleteTextView for product selection
        binding.actProduct.setOnItemClickListener((parent, view, position, id) -> {
            String selectedName = (String) parent.getItemAtPosition(position);
            for (Product product : productList) {
                if (product.getName().equals(selectedName)) {
                    selectedProduct = product;
                    updateStockInfo(product);
                    // Set default price
                    binding.etPrice.setText(String.valueOf(product.getDefaultPrice()));
                    break;
                }
            }
        });

        // Clear selection when text is cleared
        binding.actProduct.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 0) {
                    selectedProduct = null;
                    binding.tvStockInfo.setText("");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupButtons() {
        binding.btnAddToCart.setOnClickListener(v -> addToCart());
        binding.btnClear.setOnClickListener(v -> clearCart());
        binding.btnProcess.setOnClickListener(v -> showPaymentDialog());
    }

    private void showPaymentDialog() {
        List<SalesViewModel.CartItem> items = salesViewModel.getCartItems().getValue();
        if (items == null || items.isEmpty()) {
            Toast.makeText(requireContext(), R.string.cart_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        String[] paymentMethods = {"Cash", "GCash", "Maya"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.payment_method)
                .setItems(paymentMethods, (dialog, which) -> {
                    String method = paymentMethods[which];
                    if (method.equals("Cash")) {
                        processSale();
                    } else {
                        showQRPaymentDialog(method);
                    }
                })
                .show();
    }

    private void showQRPaymentDialog(String method) {
        Double total = salesViewModel.getCartTotal().getValue();
        if (total == null) total = 0.0;

        // PayMongo link generation
        long amountInCents = Math.round(total * 100);
        String secretKey = "Basic c2tfdGVzdF9qb1M5YXY5R2ZUYVVvZ1pxR0VrTkd5ckw6"; // Base64 of sk_test_...

        PayMongoService.PayMongoRequest request = new PayMongoService.PayMongoRequest(amountInCents, "Barcelona Store Payment");
        
        AlertDialog progressDialog = new MaterialAlertDialogBuilder(requireContext())
                .setMessage("Generating payment link...")
                .setCancelable(false)
                .show();

        double finalTotal = total;
        payMongoService.createPaymentLink(secretKey, request).enqueue(new Callback<PayMongoService.PayMongoResponse>() {
            @Override
            public void onResponse(Call<PayMongoService.PayMongoResponse> call, Response<PayMongoService.PayMongoResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    String checkoutUrl = response.body().data.attributes.checkoutUrl;
                    
                    // Show dialog with QR to the PayMongo Link
                    View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_qr_payment, null);
                    ImageView ivQr = dialogView.findViewById(R.id.iv_qr_code);
                    TextView tvAmount = dialogView.findViewById(R.id.tv_payment_amount);
                    TextView tvInstructions = dialogView.findViewById(R.id.tv_payment_instructions);
                    
                    tvAmount.setText(formatCurrency(finalTotal));
                    tvInstructions.setText("Scan to pay via GCash, Maya, or GrabPay (PayMongo)");
                    
                    ivQr.setImageBitmap(QRGenerator.generateQRCode(checkoutUrl, 500, 500));

                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("PayMongo Payment")
                            .setView(dialogView)
                            .setPositiveButton("Open in Browser", (d, w) -> {
                                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(checkoutUrl));
                                startActivity(intent);
                            })
                            .setNeutralButton(R.string.complete_transaction, (d, w) -> processSale())
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                } else {
                    Toast.makeText(requireContext(), "Failed to generate link", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PayMongoService.PayMongoResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openApp(String packageName) {
        android.content.Intent intent = requireContext().getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            startActivity(intent);
        } else {
            try {
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("market://details?id=" + packageName)));
            } catch (android.content.ActivityNotFoundException e) {
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
            }
        }
    }

    private void observeData() {
        // Observe available products
        salesViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                productList = products;
                List<String> productNames = new ArrayList<>();
                for (Product p : products) {
                    productNames.add(p.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireContext(),
                        R.layout.list_item_dropdown,
                        productNames
                );
                binding.actProduct.setAdapter(adapter);
            }
        });

        // Observe cart items
        salesViewModel.getCartItems().observe(getViewLifecycleOwner(), cartItems -> {
            if (cartItems == null || cartItems.isEmpty()) {
                binding.rvCart.setVisibility(View.GONE);
                binding.tvCartEmpty.setVisibility(View.VISIBLE);
            } else {
                binding.rvCart.setVisibility(View.VISIBLE);
                binding.tvCartEmpty.setVisibility(View.GONE);
                cartAdapter.submitList(new ArrayList<>(cartItems));
            }
        });

        // Observe cart total
        salesViewModel.getCartTotal().observe(getViewLifecycleOwner(), total -> {
            binding.tvTotal.setText(formatCurrency(total != null ? total : 0.0));
        });
    }

    private void updateStockInfo(Product product) {
        String stockInfo = getString(R.string.stock_format, product.getCurrentStock());
        if (product.isLowStock()) {
            stockInfo += " ⚠️ Low Stock";
        }
        binding.tvStockInfo.setText(stockInfo);
    }

    private void addToCart() {
        if (selectedProduct == null) {
            Toast.makeText(requireContext(), R.string.select_product, Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = binding.etQuantity.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();

        if (quantityStr.isEmpty()) {
            binding.tilQuantity.setError("Enter quantity");
            return;
        }
        binding.tilQuantity.setError(null);

        if (priceStr.isEmpty()) {
            binding.tilPrice.setError("Enter price");
            return;
        }
        binding.tilPrice.setError(null);

        int quantity;
        double price;
        try {
            quantity = Integer.parseInt(quantityStr);
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantity <= 0) {
            binding.tilQuantity.setError("Quantity must be greater than 0");
            return;
        }

        if (quantity > selectedProduct.getCurrentStock()) {
            Toast.makeText(requireContext(), R.string.insufficient_stock, Toast.LENGTH_SHORT).show();
            return;
        }

        if (price <= 0) {
            binding.tilPrice.setError("Price must be greater than 0");
            return;
        }

        // Add to cart
        salesViewModel.addToCart(selectedProduct, quantity, price);

        // Reset form
        resetForm();

        Toast.makeText(requireContext(), "Added to cart", Toast.LENGTH_SHORT).show();
    }

    private void resetForm() {
        binding.actProduct.setText("");
        binding.etQuantity.setText("1");
        binding.etPrice.setText("");
        binding.tvStockInfo.setText("");
        selectedProduct = null;
    }

    private void clearCart() {
        salesViewModel.clearCart();
        Toast.makeText(requireContext(), "Cart cleared", Toast.LENGTH_SHORT).show();
    }

    private void processSale() {
        List<SalesViewModel.CartItem> cartItems = salesViewModel.getCartItems().getValue();
        
        if (cartItems == null || cartItems.isEmpty()) {
            Toast.makeText(requireContext(), R.string.cart_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate stock availability before processing
        for (SalesViewModel.CartItem item : cartItems) {
            if (item.getQuantity() > item.getProduct().getCurrentStock()) {
                Toast.makeText(requireContext(), 
                        getString(R.string.insufficient_stock) + ": " + item.getProduct().getName(),
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Process the sale with callback
        salesViewModel.processSale(new SalesRepository.SaleCallback() {
            @Override
            public void onSuccess() {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), R.string.sale_complete, Toast.LENGTH_SHORT).show();
                });
            }
            
            @Override
            public void onError(String message) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Error: " + message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    public void onRemoveClick(SalesViewModel.CartItem cartItem) {
        salesViewModel.removeFromCart(cartItem);
    }

    private String formatCurrency(double amount) {
        return currencyFormat.format(amount);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
