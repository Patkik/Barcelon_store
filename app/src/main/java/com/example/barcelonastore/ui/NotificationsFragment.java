package com.example.barcelonastore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.entity.Notification;
import com.example.barcelonastore.databinding.FragmentNotificationsBinding;
import com.example.barcelonastore.ui.adapter.NotificationAdapter;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        NotificationAdapter adapter = new NotificationAdapter();
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvNotifications.setAdapter(adapter);

        android.content.SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String username = sharedPref.getString("username", "");
        String role = sharedPref.getString("role", "");

        // Find user ID from database to match with receiverId
        AppDatabase.databaseWriteExecutor.execute(() -> {
            com.example.barcelonastore.data.entity.User user = AppDatabase.getDatabase(requireContext()).userDao().getUserByUsername(username);
            String userId = user != null ? String.valueOf(user.getId()) : "";

            requireActivity().runOnUiThread(() -> {
                binding.btnMarkAllRead.setOnClickListener(v -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase.getDatabase(requireContext()).notificationDao().markAllAsReadForUser(userId, role);
                    });
                });

                binding.btnClearAll.setOnClickListener(v -> {
                    new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                            .setTitle("Clear All Notifications")
                            .setMessage("Are you sure you want to delete all notifications?")
                            .setPositiveButton("Clear All", (dialog, which) -> {
                                AppDatabase.databaseWriteExecutor.execute(() -> {
                                    AppDatabase.getDatabase(requireContext()).notificationDao().deleteAllForUser(userId, role);
                                });
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });

                AppDatabase.getDatabase(requireContext()).notificationDao().getNotificationsForUser(userId, role)
                        .observe(getViewLifecycleOwner(), notifications -> {
                            if (notifications == null || notifications.isEmpty()) {
                                binding.rvNotifications.setVisibility(View.GONE);
                                binding.tvEmptyNotifications.setVisibility(View.VISIBLE);
                            } else {
                                binding.rvNotifications.setVisibility(View.VISIBLE);
                                binding.tvEmptyNotifications.setVisibility(View.GONE);
                                adapter.submitList(notifications);
                            }
                        });
            });
        });

        adapter.setOnNotificationClickListener(notification -> {
            // Mark as read
            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase.getDatabase(requireContext()).notificationDao().markAsRead(notification.getId());
            });

            // Handle navigation based on notification content if needed
            if (notification.getSenderId() != null && !notification.getSenderId().isEmpty()) {
                try {
                    Intent intent = new Intent(getContext(), Class.forName("com.example.barcelonastore.ui.ChatDetailActivity"));
                    intent.putExtra("receiver_id", notification.getSenderId());
                    intent.putExtra("sender_name", notification.getSenderName());
                    startActivity(intent);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
