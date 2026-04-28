package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.databinding.ItemProductBinding;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private final OnProductClickListener listener;
    private final NumberFormat currencyFormat;

    public interface OnProductClickListener {
        void onEditClick(Product product);
        void onRestockClick(Product product);
        void onDeleteClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        this.currencyFormat.setCurrency(Currency.getInstance("PHP"));
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getCurrentStock() == newItem.getCurrentStock() &&
                   oldItem.getDefaultPrice() == newItem.getDefaultPrice();
        }
    };

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        android.content.SharedPreferences sharedPref = holder.itemView.getContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String role = sharedPref.getString("role", "Cashier");
        holder.bind(getItem(position), role);
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product, String role) {
            binding.tvName.setText(product.getName());
            binding.tvDescription.setText(product.getDescription());
            binding.tvPrice.setText(currencyFormat.format(product.getDefaultPrice()));
            binding.tvStock.setText(String.valueOf(product.getCurrentStock()));

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.ic_inventory)
                        .error(R.drawable.ic_inventory)
                        .centerCrop()
                        .into(binding.ivProduct);
            } else {
                binding.ivProduct.setImageResource(R.drawable.ic_inventory);
            }

            // Update Status Badge
            if (product.getCurrentStock() <= 0) {
                binding.tvProductStatus.setText(R.string.status_out_of_stock);
                binding.tvProductStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        itemView.getContext().getColor(R.color.error)));
                binding.tvProductStatus.setVisibility(View.VISIBLE);
            } else if (product.isLowStock()) {
                binding.tvProductStatus.setText(R.string.status_low_stock);
                binding.tvProductStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        itemView.getContext().getColor(R.color.warning)));
                binding.tvProductStatus.setVisibility(View.VISIBLE);
            } else {
                binding.tvProductStatus.setText(R.string.status_in_stock);
                binding.tvProductStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        itemView.getContext().getColor(R.color.success)));
                binding.tvProductStatus.setVisibility(View.VISIBLE);
            }

            // Show warning icon for low stock
            if (product.isLowStock()) {
                binding.ivWarning.setVisibility(View.VISIBLE);
            } else {
                binding.ivWarning.setVisibility(View.GONE);
            }

            if ("Cashier".equalsIgnoreCase(role)) {
                binding.btnEdit.setVisibility(View.GONE);
                binding.btnRestock.setVisibility(View.GONE); // Cashiers restricted from restock
                binding.getRoot().setOnLongClickListener(null); // Disable delete for cashier
            } else {
                binding.btnEdit.setVisibility(View.VISIBLE);
                binding.btnRestock.setVisibility(View.VISIBLE);
                // Long click for delete
                binding.getRoot().setOnLongClickListener(v -> {
                    if (listener != null) {
                        listener.onDeleteClick(product);
                    }
                    return true;
                });
            }

            // Click listeners
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(product);
                }
            });

            binding.btnRestock.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRestockClick(product);
                }
            });
        }
    }
}
