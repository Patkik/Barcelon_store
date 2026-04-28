package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.barcelonastore.data.entity.PurchaseOrder;
import com.example.barcelonastore.databinding.ItemPurchaseOrderBinding;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class PurchaseOrderAdapter extends ListAdapter<PurchaseOrder, PurchaseOrderAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public interface OnOrderClickListener {
        void onUpdateStatusClick(PurchaseOrder order);
    }

    public PurchaseOrderAdapter(OnOrderClickListener listener) {
        super(new DiffUtil.ItemCallback<PurchaseOrder>() {
            @Override
            public boolean areItemsTheSame(@NonNull PurchaseOrder oldItem, @NonNull PurchaseOrder newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull PurchaseOrder oldItem, @NonNull PurchaseOrder newItem) {
                return oldItem.getStatus().equals(newItem.getStatus()) && 
                       oldItem.getQuantity() == newItem.getQuantity();
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPurchaseOrderBinding binding = ItemPurchaseOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemPurchaseOrderBinding binding;

        OrderViewHolder(ItemPurchaseOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PurchaseOrder order) {
            binding.tvOrderId.setText("Order #" + order.getId());
            binding.tvItemName.setText("Item: " + order.getItemName());
            binding.tvQuantity.setText("Quantity: " + order.getQuantity());
            binding.tvOrderStatus.setText(order.getStatus());
            
            if (order.getDeliveryDate() > 0) {
                binding.tvDeliveryDate.setText("Expected: " + dateFormat.format(order.getDeliveryDate()));
                binding.tvDeliveryDate.setVisibility(View.VISIBLE);
            } else {
                binding.tvDeliveryDate.setVisibility(View.GONE);
            }

            binding.btnUpdateStatus.setOnClickListener(v -> listener.onUpdateStatusClick(order));
        }
    }
}
