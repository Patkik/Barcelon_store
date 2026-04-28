package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.databinding.ItemCartBinding;
import com.example.barcelonastore.viewmodel.SalesViewModel;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public class CartAdapter extends ListAdapter<SalesViewModel.CartItem, CartAdapter.CartViewHolder> {

    private final OnCartItemClickListener listener;
    private final NumberFormat currencyFormat;

    public interface OnCartItemClickListener {
        void onRemoveClick(SalesViewModel.CartItem cartItem);
    }

    public CartAdapter(OnCartItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        this.currencyFormat.setCurrency(Currency.getInstance("PHP"));
    }

    private static final DiffUtil.ItemCallback<SalesViewModel.CartItem> DIFF_CALLBACK = 
            new DiffUtil.ItemCallback<SalesViewModel.CartItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull SalesViewModel.CartItem oldItem, 
                                       @NonNull SalesViewModel.CartItem newItem) {
            return oldItem.getProduct().getId() == newItem.getProduct().getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull SalesViewModel.CartItem oldItem, 
                                          @NonNull SalesViewModel.CartItem newItem) {
            return oldItem.getQuantity() == newItem.getQuantity() &&
                   oldItem.getAdjustedPrice() == newItem.getAdjustedPrice();
        }
    };

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SalesViewModel.CartItem cartItem) {
            binding.tvProductName.setText(cartItem.getProduct().getName());
            
            String details = cartItem.getQuantity() + " x " + 
                           currencyFormat.format(cartItem.getAdjustedPrice());
            binding.tvDetails.setText(details);
            
            binding.tvSubtotal.setText(currencyFormat.format(cartItem.getSubtotal()));

            binding.btnRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveClick(cartItem);
                }
            });
        }
    }
}
