package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.data.dao.SaleItemDao;
import com.example.barcelonastore.databinding.ItemTopProductBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TopProductAdapter extends RecyclerView.Adapter<TopProductAdapter.ViewHolder> {
    private List<SaleItemDao.ProductSalesCount> salesCountList = new ArrayList<>();
    private Map<Long, String> productNameCache = new HashMap<>();

    public void setSalesCountList(List<SaleItemDao.ProductSalesCount> list) {
        this.salesCountList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setProductNameCache(Map<Long, String> cache) {
        this.productNameCache = cache != null ? cache : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopProductBinding binding = ItemTopProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SaleItemDao.ProductSalesCount salesCount = salesCountList.get(position);
        holder.bind(salesCount, position + 1);
    }

    @Override
    public int getItemCount() {
        return Math.min(salesCountList.size(), 5); // Top 5 only
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemTopProductBinding binding;

        ViewHolder(ItemTopProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SaleItemDao.ProductSalesCount salesCount, int rank) {
            binding.tvRank.setText(String.valueOf(rank));
            binding.tvQuantity.setText(salesCount.totalQty + " sold");
            
            // Use cached name instead of observeForever
            String productName = productNameCache.get(salesCount.productId);
            if (productName != null) {
                binding.tvName.setText(productName);
            } else {
                binding.tvName.setText("Product #" + salesCount.productId);
            }
        }
    }
}
