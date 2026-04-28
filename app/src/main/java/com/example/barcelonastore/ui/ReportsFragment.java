package com.example.barcelonastore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.R;
import com.example.barcelonastore.adapter.TopProductAdapter;
import com.example.barcelonastore.data.dao.SaleItemDao;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.SaleWithItems;
import com.example.barcelonastore.databinding.FragmentReportsBinding;
import com.example.barcelonastore.util.PdfGenerator;
import com.example.barcelonastore.viewmodel.ProductViewModel;
import com.example.barcelonastore.viewmodel.SalesViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import androidx.appcompat.app.AlertDialog;
import android.widget.Toast;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private ProductViewModel productViewModel;
    private SalesViewModel salesViewModel;
    private TopProductAdapter topProductAdapter;
    private final NumberFormat currencyFormat;
    private Map<Long, String> productNameCache = new HashMap<>();

    // Time period constants
    private static final int PERIOD_DAILY = 0;
    private static final int PERIOD_WEEKLY = 1;
    private static final int PERIOD_MONTHLY = 2;
    
    private int currentPeriod = PERIOD_DAILY;

    public ReportsFragment() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        currencyFormat.setCurrency(Currency.getInstance("PHP"));
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModels();
        setupRecyclerView();
        setupPeriodChips();
        setupButtons();
        observeData();
        loadSalesData();
    }

    private void setupViewModels() {
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        salesViewModel = new ViewModelProvider(requireActivity()).get(SalesViewModel.class);
    }

    private void setupRecyclerView() {
        topProductAdapter = new TopProductAdapter();
        binding.rvTopProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopProducts.setAdapter(topProductAdapter);
    }

    private void setupButtons() {
        binding.btnGeneratePdf.setOnClickListener(v -> {
            showExportOptionsDialog();
        });
    }

    private void showExportOptionsDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_export_reports, null);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .create();

        // Ensure the dialog window background is transparent to show our rounded corners
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        dialogView.findViewById(R.id.btn_export_today).setOnClickListener(v -> {
            exportSalesForPeriod(PERIOD_DAILY);
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_export_week).setOnClickListener(v -> {
            exportSalesForPeriod(PERIOD_WEEKLY);
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_export_month).setOnClickListener(v -> {
            exportSalesForPeriod(PERIOD_MONTHLY);
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_export_custom).setOnClickListener(v -> {
            showDateRangePicker();
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_export_all).setOnClickListener(v -> {
            exportSalesForRange(0, Long.MAX_VALUE);
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDateRangePicker() {
        MaterialDatePicker<androidx.core.util.Pair<Long, Long>> dateRangePicker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Select Date Range")
                        .build();

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null && selection.first != null && selection.second != null) {
                // Adjust selection.second to end of day
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selection.second);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                calendar.set(Calendar.MILLISECOND, 999);
                
                exportSalesForRange(selection.first, calendar.getTimeInMillis());
            }
        });

        dateRangePicker.show(getChildFragmentManager(), "DATE_RANGE_PICKER");
    }

    private void exportSalesForPeriod(int period) {
        long[] range = getDateRangeForPeriod(period);
        exportSalesForRange(range[0], range[1]);
    }

    private void exportSalesForRange(long startDate, long endDate) {
        Toast.makeText(getContext(), "Preparing report...", Toast.LENGTH_SHORT).show();
        
        LiveData<List<SaleWithItems>> salesLiveData = salesViewModel.getSalesWithItemsBetweenDates(startDate, endDate);
        salesLiveData.observe(getViewLifecycleOwner(), new Observer<List<SaleWithItems>>() {
            @Override
            public void onChanged(List<SaleWithItems> sales) {
                salesLiveData.removeObserver(this);
                
                if (sales != null && !sales.isEmpty()) {
                    // Run PDF generation in background thread to prevent UI freeze/crash
                    new Thread(() -> {
                        PdfGenerator.generateSalesReport(requireContext(), sales, productNameCache);
                    }).start();
                } else {
                    Toast.makeText(getContext(), "No sales data found for the selected range", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setupPeriodChips() {
        binding.chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_daily) {
                currentPeriod = PERIOD_DAILY;
            } else if (checkedId == R.id.chip_weekly) {
                currentPeriod = PERIOD_WEEKLY;
            } else if (checkedId == R.id.chip_monthly) {
                currentPeriod = PERIOD_MONTHLY;
            }
            loadSalesData();
        });
    }

    private void observeData() {
        // Observe inventory stats
        productViewModel.getProductCount().observe(getViewLifecycleOwner(), count -> {
            binding.tvReportTotalProducts.setText(String.valueOf(count != null ? count : 0));
        });

        productViewModel.getLowStockCount().observe(getViewLifecycleOwner(), count -> {
            binding.tvReportLowStock.setText(String.valueOf(count != null ? count : 0));
        });

        productViewModel.getTotalInventoryValue().observe(getViewLifecycleOwner(), value -> {
            binding.tvReportInventoryValue.setText(formatCurrency(value != null ? value : 0.0));
        });

        // Build product name cache first, then observe top selling products
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                Map<Long, String> cache = new HashMap<>();
                for (Product p : products) {
                    cache.put(p.getId(), p.getName());
                }
                productNameCache = cache;
                topProductAdapter.setProductNameCache(cache);
            }
        });

        // Observe top selling products
        salesViewModel.getTopSellingProducts().observe(getViewLifecycleOwner(), this::updateTopProducts);
    }

    private void loadSalesData() {
        long[] dateRange = getDateRangeForPeriod(currentPeriod);
        long startDate = dateRange[0];
        long endDate = dateRange[1];

        // Observe sales data for selected period
        salesViewModel.getSaleCountForPeriod(startDate, endDate).observe(getViewLifecycleOwner(), count -> {
            binding.tvTransactionCount.setText(String.valueOf(count != null ? count : 0));
        });

        salesViewModel.getTotalSalesForPeriod(startDate, endDate).observe(getViewLifecycleOwner(), total -> {
            binding.tvTotalRevenue.setText(formatCurrency(total != null ? total : 0.0));
        });

        // Update chart for the selected period
        salesViewModel.getSalesWithItemsBetweenDates(startDate, endDate).observe(getViewLifecycleOwner(), sales -> {
            if (sales != null) {
                updateReportsChart(sales);
            }
        });
    }

    private void updateReportsChart(List<SaleWithItems> sales) {
        BarChart chart = binding.reportsSalesChart;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.getLegend().setEnabled(false);
        chart.getXAxis().setDrawGridLines(false);
        chart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        chart.getAxisRight().setEnabled(false);

        Map<String, Double> aggregatedData = new java.util.TreeMap<>();
        SimpleDateFormat format;
        
        if (currentPeriod == PERIOD_DAILY) {
            format = new SimpleDateFormat("HH:00", Locale.getDefault());
            // Initialize 24 hours
            for (int i = 0; i < 24; i++) {
                aggregatedData.put(String.format("%02d:00", i), 0.0);
            }
        } else if (currentPeriod == PERIOD_WEEKLY) {
            format = new SimpleDateFormat("EEE", Locale.getDefault());
            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            for (String day : days) aggregatedData.put(day, 0.0);
        } else {
            format = new SimpleDateFormat("MM/dd", Locale.getDefault());
        }

        for (SaleWithItems sale : sales) {
            String label = format.format(new java.util.Date(sale.sale.getSaleDate()));
            if (currentPeriod != PERIOD_MONTHLY || aggregatedData.containsKey(label)) {
                aggregatedData.put(label, aggregatedData.getOrDefault(label, 0.0) + sale.sale.getTotalAmount());
            } else if (currentPeriod == PERIOD_MONTHLY) {
                aggregatedData.put(label, aggregatedData.getOrDefault(label, 0.0) + sale.sale.getTotalAmount());
            }
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> entry : aggregatedData.entrySet()) {
            entries.add(new BarEntry(i++, entry.getValue().floatValue()));
            labels.add(entry.getKey());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Sales");
        dataSet.setColor(getResources().getColor(R.color.primary));
        dataSet.setValueTextColor(getResources().getColor(R.color.text_primary));

        BarData barData = new BarData(dataSet);
        chart.setData(barData);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setGranularity(1f);
        chart.animateY(1000);
        chart.invalidate();
    }

    private long[] getDateRangeForPeriod(int period) {
        Calendar calendar = Calendar.getInstance();
        long endDate = calendar.getTimeInMillis();

        // Reset to start of day
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        switch (period) {
            case PERIOD_WEEKLY:
                calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
                break;
            case PERIOD_MONTHLY:
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case PERIOD_DAILY:
            default:
                // Already at start of today
                break;
        }

        long startDate = calendar.getTimeInMillis();
        return new long[]{startDate, endDate};
    }

    private void updateTopProducts(List<SaleItemDao.ProductSalesCount> topProducts) {
        if (topProducts != null) {
            topProductAdapter.setSalesCountList(topProducts);
        }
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
