package com.example.barcelonastore.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.data.entity.Supplier;
import com.example.barcelonastore.databinding.ItemSupplierBinding;

public class SupplierAdapter extends ListAdapter<Supplier, SupplierAdapter.SupplierViewHolder> {

    private final OnSupplierClickListener listener;

    public interface OnSupplierClickListener {
        void onEditClick(Supplier supplier);
        void onDeleteClick(Supplier supplier);
        void onCallClick(Supplier supplier);
        void onSmsClick(Supplier supplier);
        void onEmailClick(Supplier supplier);
    }

    public SupplierAdapter(OnSupplierClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Supplier> DIFF_CALLBACK = new DiffUtil.ItemCallback<Supplier>() {
        @Override
        public boolean areItemsTheSame(@NonNull Supplier oldItem, @NonNull Supplier newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Supplier oldItem, @NonNull Supplier newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   safeEquals(oldItem.getContactNumber(), newItem.getContactNumber()) &&
                   safeEquals(oldItem.getEmail(), newItem.getEmail());
        }

        private boolean safeEquals(String a, String b) {
            if (a == null && b == null) return true;
            if (a == null || b == null) return false;
            return a.equals(b);
        }
    };

    @NonNull
    @Override
    public SupplierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSupplierBinding binding = ItemSupplierBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SupplierViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class SupplierViewHolder extends RecyclerView.ViewHolder {
        private final ItemSupplierBinding binding;

        SupplierViewHolder(ItemSupplierBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Supplier supplier) {
            binding.tvName.setText(supplier.getName());
            
            String contact = supplier.getContactNumber();
            binding.tvContact.setText(contact != null && !contact.isEmpty() ? contact : "No phone");
            
            String email = supplier.getEmail();
            binding.tvEmail.setText(email != null && !email.isEmpty() ? email : "No email");

            // Click listeners
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(supplier);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(supplier);
                }
            });

            binding.btnCall.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCallClick(supplier);
                }
            });

            binding.btnSms.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSmsClick(supplier);
                }
            });

            binding.btnEmail.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEmailClick(supplier);
                }
            });
        }
    }
}
