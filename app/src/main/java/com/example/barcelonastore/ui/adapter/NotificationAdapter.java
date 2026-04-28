package com.example.barcelonastore.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.data.entity.Notification;
import com.example.barcelonastore.databinding.ItemNotificationBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationAdapter extends ListAdapter<Notification, NotificationAdapter.NotificationViewHolder> {

    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
    }

    public void setOnNotificationClickListener(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public NotificationAdapter() {
        super(new DiffUtil.ItemCallback<Notification>() {
            @Override
            public boolean areItemsTheSame(@NonNull Notification oldItem, @NonNull Notification newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull Notification oldItem, @NonNull Notification newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) &&
                        oldItem.getMessage().equals(newItem.getMessage()) &&
                        oldItem.getTimestamp() == newItem.getTimestamp();
            }
        });
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = getItem(position);
        holder.bind(notification);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNotificationClick(notification);
            }
        });
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        private final ItemNotificationBinding binding;
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());

        public NotificationViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Notification notification) {
            binding.tvNotificationTitle.setText(notification.getTitle());
            binding.tvNotificationMessage.setText(notification.getMessage());
            binding.tvNotificationTime.setText(dateFormat.format(new Date(notification.getTimestamp())));

            // Highlight unread notifications
            int color;
            if (!notification.isRead()) {
                color = androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.example.barcelonastore.R.color.unread_notification_bg);
                binding.tvNotificationTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                binding.tvNotificationTitle.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.example.barcelonastore.R.color.text_primary));
            } else {
                color = androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.example.barcelonastore.R.color.read_notification_bg);
                binding.tvNotificationTitle.setTypeface(null, android.graphics.Typeface.NORMAL);
                binding.tvNotificationTitle.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.example.barcelonastore.R.color.text_secondary));
            }
            binding.getRoot().setCardBackgroundColor(color);
        }
    }
}
