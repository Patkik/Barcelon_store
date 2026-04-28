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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.R;
import com.example.barcelonastore.adapter.LowStockAdapter;
import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.data.entity.User;
import com.example.barcelonastore.databinding.FragmentDashboardBinding;
import com.example.barcelonastore.viewmodel.ProductViewModel;
import com.example.barcelonastore.viewmodel.SalesViewModel;
import com.example.barcelonastore.viewmodel.SupplierViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment implements LowStockAdapter.OnLowStockClickListener {

    private FragmentDashboardBinding binding;
    private ProductViewModel productViewModel;
    private SalesViewModel salesViewModel;
    private SupplierViewModel supplierViewModel;
    private LowStockAdapter lowStockAdapter;
    private final NumberFormat currencyFormat;

    public DashboardFragment() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        currencyFormat.setCurrency(Currency.getInstance("PHP"));
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModels();
        setupRecyclerView();
        setupQuickActions();
    }

    private void setupViewModels() {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        salesViewModel = new ViewModelProvider(this).get(SalesViewModel.class);
        supplierViewModel = new ViewModelProvider(this).get(SupplierViewModel.class);
        observeData();
    }

    private void setupRecyclerView() {
        lowStockAdapter = new LowStockAdapter(this);
        binding.rvLowStock.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvLowStock.setAdapter(lowStockAdapter);
    }

    private void setupQuickActions() {
        binding.btnQuickAddProduct.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(R.id.productsFragment);
        });

        binding.btnQuickNewSale.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(R.id.checkoutFragment);
        });
    }

    private void observeData() {
        android.content.SharedPreferences sharedPref = getActivity().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String role = sharedPref.getString("role", "Staff");
        String username = sharedPref.getString("username", "Admin");
        String fullName = sharedPref.getString("full_name", username);
        boolean isAdmin = "Admin".equalsIgnoreCase(role);
        boolean isCashier = "Cashier".equalsIgnoreCase(role) || "Staff".equalsIgnoreCase(role);

        String greeting = getTimeBasedGreeting();
        binding.tvGreeting.setText(greeting + ", " + fullName);

        // Update UI based on role directly here
        if (!isAdmin && !isCashier) {
            binding.tvTotalSales.setText(R.string.restricted);
            binding.tvInventoryValue.setText(R.string.restricted);
            binding.salesChart.setVisibility(View.GONE);
        } else {
            binding.salesChart.setVisibility(View.VISIBLE);
        }

        // Observe product count
        productViewModel.getProductCount().observe(getViewLifecycleOwner(), count -> {
            binding.tvTotalProducts.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe low stock count
        productViewModel.getLowStockCount().observe(getViewLifecycleOwner(), count -> {
            binding.tvLowStock.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe total sales (Admin and Cashier can see total sales for the day/overall depending on business logic, here we keep it for both if specified)
        salesViewModel.getTotalSales().observe(getViewLifecycleOwner(), total -> {
            if (isAdmin || isCashier) {
                binding.tvTotalSales.setText(formatCurrency(total != null ? total : 0.0));
            } else {
                binding.tvTotalSales.setText(R.string.restricted);
            }
        });

        // Observe inventory value (Admin only usually, but let's check)
        productViewModel.getTotalInventoryValue().observe(getViewLifecycleOwner(), value -> {
            if (isAdmin) {
                binding.tvInventoryValue.setText(formatCurrency(value != null ? value : 0.0));
            } else {
                binding.tvInventoryValue.setText(R.string.restricted);
            }
        });

        // Observe all sales to update chart
        salesViewModel.getAllSales().observe(getViewLifecycleOwner(), sales -> {
            if (isAdmin || isCashier) {
                if (sales != null && !sales.isEmpty()) {
                    updateChartWithRealData(sales);
                } else {
                    setupChart(); // Show sample data if no sales yet
                }
            }
        });

        // Observe low stock products
        productViewModel.getLowStockProducts().observe(getViewLifecycleOwner(), this::updateLowStockList);
    }

    private String getTimeBasedGreeting() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int hour = calendar.get(java.util.Calendar.HOUR_OF_DAY);

        if (hour >= 0 && hour < 12) {
            return "Good Morning";
        } else if (hour >= 12 && hour < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }

    private void setupChart() {
        LineChart chart = binding.salesChart;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.getLegend().setEnabled(true);
        chart.getXAxis().setDrawGridLines(false);
        chart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        chart.getAxisRight().setEnabled(false);
        
        // Sample data for now - will be replaced with real sales data later
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 1000));
        entries.add(new Entry(1, 2200));
        entries.add(new Entry(2, 1500));
        entries.add(new Entry(3, 3000));
        entries.add(new Entry(4, 2500));
        entries.add(new Entry(5, 4200));
        entries.add(new Entry(6, 3800));

        LineDataSet dataSet = new LineDataSet(entries, "Sample Sales (PHP)");
        styleDataSet(dataSet);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);
        chart.animateX(1000);
        chart.invalidate(); // refresh
    }

    private void updateChartWithRealData(List<com.example.barcelonastore.data.entity.Sale> sales) {
        LineChart chart = binding.salesChart;
        
        // Group sales by day for the last 7 days
        java.util.Map<String, Double> daySales = new java.util.TreeMap<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("MM/dd", Locale.getDefault());
        java.util.Calendar cal = java.util.Calendar.getInstance();
        
        // Initialize last 7 days with 0
        for (int i = 6; i >= 0; i--) {
            java.util.Calendar tempCal = java.util.Calendar.getInstance();
            tempCal.add(java.util.Calendar.DAY_OF_YEAR, -i);
            daySales.put(dayFormat.format(tempCal.getTime()), 0.0);
        }

        // Aggregate actual sales
        for (com.example.barcelonastore.data.entity.Sale sale : sales) {
            String dateStr = dayFormat.format(new java.util.Date(sale.getSaleDate()));
            if (daySales.containsKey(dateStr)) {
                daySales.put(dateStr, daySales.get(dateStr) + sale.getTotalAmount());
            }
        }

        List<Entry> entries = new ArrayList<>();
        int index = 0;
        final List<String> xAxisLabels = new ArrayList<>();
        for (java.util.Map.Entry<String, Double> entry : daySales.entrySet()) {
            entries.add(new Entry(index, entry.getValue().floatValue()));
            xAxisLabels.add(entry.getKey());
            index++;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Weekly Sales (PHP)");
        styleDataSet(dataSet);

        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xAxisLabels));
        chart.getXAxis().setGranularity(1f);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);
        chart.animateX(1000);
        chart.invalidate();
    }

    private void styleDataSet(LineDataSet dataSet) {
        dataSet.setColor(getResources().getColor(R.color.primary));
        dataSet.setValueTextColor(getResources().getColor(R.color.text_primary));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setCircleColor(getResources().getColor(R.color.primary));
        dataSet.setDrawFilled(true);
        dataSet.setFillDrawable(androidx.core.content.ContextCompat.getDrawable(requireContext(), R.drawable.bg_theme_gradient));
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawValues(true);
    }

    private void updateLowStockList(List<Product> products) {
        if (products == null || products.isEmpty()) {
            binding.rvLowStock.setVisibility(View.GONE);
            binding.tvNoLowStock.setVisibility(View.VISIBLE);
        } else {
            binding.rvLowStock.setVisibility(View.VISIBLE);
            binding.tvNoLowStock.setVisibility(View.GONE);
            lowStockAdapter.submitList(products);
        }
    }

    private String formatCurrency(double amount) {
        return currencyFormat.format(amount);
    }

    @Override
    public void onContactSupplierClick(Product product) {
        if (product.getSupplierId() != null && product.getSupplierId() > 0) {
            supplierViewModel.getSupplierById(product.getSupplierId()).observe(getViewLifecycleOwner(), supplier -> {
                if (supplier != null) {
                    // Check if supplier has an app account
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        User supplierUser = AppDatabase.getDatabase(getContext())
                                .userDao()
                                .getSupplierUserByCompanyName(supplier.getName());

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                if (supplierUser != null && supplierUser.getUid() != null && !supplierUser.getUid().isEmpty()) {
                                    // Start direct chat
                                    Intent intent = new Intent(getContext(), ChatDetailActivity.class);
                                    intent.putExtra("receiver_id", supplierUser.getUid());
                                    intent.putExtra("sender_name", supplierUser.getFullName());
                                    startActivity(intent);
                                } else {
                                    // Fallback to existing contact options
                                    showContactSupplierDialog(supplier, product);
                                }
                            });
                        }
                    });
                } else {
                    Toast.makeText(getContext(), "Supplier not found", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "No supplier assigned to this product", Toast.LENGTH_SHORT).show();
        }
    }

    private void showContactSupplierDialog(Supplier supplier, Product product) {
        String[] options = {"Call", "Send SMS", "Send Email"};
        String message = "Barcelon Store requests restock of " + product.getName() + 
            ". Current stock: " + product.getCurrentStock() + " units.";
        
        new AlertDialog.Builder(requireContext())
            .setTitle("Contact " + supplier.getName())
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0: // Call
                        Intent callIntent = new Intent(Intent.ACTION_DIAL);
                        callIntent.setData(Uri.parse("tel:" + supplier.getContactNumber()));
                        startActivity(callIntent);
                        break;
                    case 1: // SMS
                        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
                        smsIntent.setData(Uri.parse("smsto:" + supplier.getContactNumber()));
                        smsIntent.putExtra("sms_body", message);
                        startActivity(smsIntent);
                        break;
                    case 2: // Email
                        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                        emailIntent.setData(Uri.parse("mailto:" + supplier.getEmail()));
                        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Restock Request - " + product.getName());
                        emailIntent.putExtra(Intent.EXTRA_TEXT, message);
                        startActivity(emailIntent);
                        break;
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onRestockClick(Product product) {
        android.content.SharedPreferences sharedPref = getActivity().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String role = sharedPref.getString("role", "Cashier");
        if (!"Admin".equalsIgnoreCase(role)) {
            Toast.makeText(getContext(), "Restock is restricted to Admin only", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show restock dialog
        RestockDialogFragment dialog = RestockDialogFragment.newInstance(
                product.getId(),
                product.getName(),
                product.getCurrentStock()
        );
        dialog.show(getChildFragmentManager(), "RestockDialog");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
