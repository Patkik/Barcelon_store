package com.example.barcelonastore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.ChatMessage;
import com.example.barcelonastore.data.entity.Message;
import com.example.barcelonastore.databinding.FragmentChatBinding;
import com.example.barcelonastore.ui.adapter.ChatAdapter;
import com.example.barcelonastore.ui.viewmodel.ChatViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

import com.example.barcelonastore.ui.adapter.SearchUserAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.RecyclerView;

@AndroidEntryPoint
public class ChatFragment extends Fragment {
    private FragmentChatBinding binding;
    private ChatViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        
        setupChatList();
        observeRecentChats();

        binding.fabNewChat.setOnClickListener(v -> showSearchUserDialog());
    }

    private void showSearchUserDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_search_user, null);
        SearchView searchView = dialogView.findViewById(R.id.searchView);
        RecyclerView rvUsers = dialogView.findViewById(R.id.rvUsers);
        
        SearchUserAdapter adapter = new SearchUserAdapter();
        rvUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvUsers.setAdapter(adapter);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setTitle("Start New Chat")
                .setNegativeButton("Cancel", null)
                .show();

        adapter.setOnUserClickListener(user -> {
            Intent intent = new Intent(getContext(), ChatDetailActivity.class);
            intent.putExtra("sender_name", user.getFullName());
            intent.putExtra("receiver_id", user.getUid()); // Use Firebase UID instead of username
            startActivity(intent);
            dialog.dismiss();
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.searchUsers(query).observe(getViewLifecycleOwner(), users -> {
                    if (users != null) {
                        java.util.Map<String, com.example.barcelonastore.data.entity.User> uniqueUsers = new java.util.LinkedHashMap<>();
                        for (com.example.barcelonastore.data.entity.User u : users) {
                            String key = u.getUid() != null && !u.getUid().isEmpty() ? u.getUid() : String.valueOf(u.getId());
                            if (!uniqueUsers.containsKey(key)) {
                                uniqueUsers.put(key, u);
                            }
                        }
                        adapter.setUsers(new ArrayList<>(uniqueUsers.values()));
                    }
                });
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.length() >= 2) {
                    viewModel.searchUsers(newText).observe(getViewLifecycleOwner(), users -> {
                        if (users != null) {
                            java.util.Map<String, com.example.barcelonastore.data.entity.User> uniqueUsers = new java.util.LinkedHashMap<>();
                            for (com.example.barcelonastore.data.entity.User u : users) {
                                String key = u.getUid() != null && !u.getUid().isEmpty() ? u.getUid() : String.valueOf(u.getId());
                                if (!uniqueUsers.containsKey(key)) {
                                    uniqueUsers.put(key, u);
                                }
                            }
                            adapter.setUsers(new ArrayList<>(uniqueUsers.values()));
                        }
                    });
                }
                return true;
            }
        });
    }

    private void observeRecentChats() {
        viewModel.messages.observe(getViewLifecycleOwner(), messages -> {
            if (messages != null) {
                updateChatList(messages);
            }
        });
        viewModel.listenForRecentChats();
    }

    private void updateChatList(List<Message> messages) {
        com.example.barcelonastore.data.AppDatabase.databaseWriteExecutor.execute(() -> {
            List<ChatMessage> chatMessages = new ArrayList<>();
            Set<String> uniqueUsers = new HashSet<>();
            
            String currentUserId = viewModel.getCurrentUserId();
            if (currentUserId == null) return;

            // Sort messages by timestamp descending to get the latest first
            List<Message> sortedMessages = new ArrayList<>(messages);
            Collections.sort(sortedMessages, (m1, m2) -> {
                if (m1.getTimestamp() == null || m2.getTimestamp() == null) return 0;
                return m2.getTimestamp().compareTo(m1.getTimestamp());
            });

            for (Message msg : sortedMessages) {
                String sender = msg.getSenderId();
                String receiver = msg.getReceiverId();
                
                if (sender == null || receiver == null) continue;
                
                String otherUserId;
                if (sender.equals(currentUserId)) {
                    otherUserId = receiver;
                } else if (receiver.equals(currentUserId)) {
                    otherUserId = sender;
                } else {
                    continue;
                }

                if (!uniqueUsers.contains(otherUserId)) {
                    uniqueUsers.add(otherUserId);
                    
                    com.example.barcelonastore.data.entity.User user = viewModel.getUserByUid(otherUserId);
                    String displayName = (user != null) ? user.getFullName() : "User " + otherUserId;
                    
                    String timeStr = "Just now";
                    if (msg.getTimestamp() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                        timeStr = sdf.format(msg.getTimestamp().toDate());
                    }
                    
                    chatMessages.add(new ChatMessage(otherUserId, displayName, msg.getMessageText(), timeStr, R.drawable.ic_user));
                }
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (chatMessages.isEmpty()) {
                        binding.tvEmptyChat.setVisibility(View.VISIBLE);
                        binding.rvChatList.setVisibility(View.GONE);
                    } else {
                        binding.tvEmptyChat.setVisibility(View.GONE);
                        binding.rvChatList.setVisibility(View.VISIBLE);
                        
                        ChatAdapter adapter = new ChatAdapter(chatMessages);
                        adapter.setOnChatClickListener(chat -> {
                            Intent intent = new Intent(getContext(), ChatDetailActivity.class);
                            intent.putExtra("sender_name", chat.getSenderName());
                            intent.putExtra("receiver_id", chat.getReceiverId());
                            startActivity(intent);
                        });
                        binding.rvChatList.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
                        binding.rvChatList.setAdapter(adapter);
                    }
                });
            }
        });
    }

    private void setupChatList() {
        binding.rvChatList.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
