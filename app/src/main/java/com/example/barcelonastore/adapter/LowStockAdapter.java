package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.databinding.ItemLowStockBinding;

public class LowStockAdapter extends ListAdapter<Product, LowStockAdapter.LowStockViewHolder> {

    private final OnLowStockClickListener listener;

    public interface OnLowStockClickListener {
        void onContactSupplierClick(Product product);
        void onRestockClick(Product product);
    }

    public LowStockAdapter(OnLowStockClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getCurrentStock() == newItem.getCurrentStock();
        }
    };

    @NonNull
    @Override
    public LowStockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLowStockBinding binding = ItemLowStockBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LowStockViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LowStockViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class LowStockViewHolder extends RecyclerView.ViewHolder {
        private final ItemLowStockBinding binding;

        LowStockViewHolder(ItemLowStockBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product) {
            binding.tvName.setText(product.getName());
            binding.tvStock.setText(product.getCurrentStock() + " units remaining (min: " + 
                                   product.getMinStockThreshold() + ")");

            binding.btnContact.setOnClickListener(v -> {
                if (listener != null) {
                    if (product.getSupplierId() != null && product.getSupplierId() > 0) {
                        listener.onContactSupplierClick(product);
                    } else {
                        // If no supplier, trigger restock
                        listener.onRestockClick(product);
                    }
                }
            });

            // Make entire card clickable for restock
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRestockClick(product);
                }
            });
        }
    }
}
