package com.example.barcelonastore.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.barcelonastore.data.entity.Message;
import com.example.barcelonastore.databinding.ActivityChatDetailBinding;
import com.example.barcelonastore.ui.adapter.MessageAdapter;
import com.example.barcelonastore.ui.viewmodel.ChatViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ChatDetailActivity extends AppCompatActivity {

    private ActivityChatDetailBinding binding;
    private ChatViewModel viewModel;
    private MessageAdapter adapter;
    private String receiverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);

        String senderName = getIntent().getStringExtra("sender_name");
        receiverId = getIntent().getStringExtra("receiver_id"); // Kani dapat ang Firebase UID
        
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(senderName != null ? senderName : "Chat");
        }

        setupRecyclerView();
        observeMessages();

        if (receiverId != null) {
            viewModel.listenForMessages(receiverId);
        }

        binding.btnSend.setOnClickListener(v -> {
            String messageText = binding.etMessage.getText().toString().trim();
            if (!messageText.isEmpty() && receiverId != null) {
                viewModel.sendMessage(receiverId, messageText);
                binding.etMessage.setText("");
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new MessageAdapter(viewModel.getCurrentUserId());
        binding.rvMessages.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMessages.setAdapter(adapter);
    }

    private void observeMessages() {
        viewModel.messages.observe(this, messages -> {
            adapter.setMessages(messages);
            if (!messages.isEmpty()) {
                binding.rvMessages.smoothScrollToPosition(messages.size() - 1);
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
