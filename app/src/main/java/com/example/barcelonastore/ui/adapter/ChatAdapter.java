package com.example.barcelonastore.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.ChatMessage;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> chatList;
    private OnChatClickListener listener;

    public interface OnChatClickListener {
        void onChatClick(ChatMessage chat);
    }

    public ChatAdapter(List<ChatMessage> chatList) {
        this.chatList = chatList;
    }

    public void setOnChatClickListener(OnChatClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_list, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage chat = chatList.get(position);
        holder.tvSenderName.setText(chat.getSenderName());
        holder.tvLastMessage.setText(chat.getLastMessage());
        holder.tvChatTime.setText(chat.getTime());
        holder.ivProfile.setImageResource(chat.getProfileImage());

        holder.cardChat.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChatClick(chat);
            } else {
                Toast.makeText(v.getContext(), "Opening chat with " + chat.getSenderName(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSenderName, tvLastMessage, tvChatTime;
        ImageView ivProfile;
        MaterialCardView cardChat;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSenderName = itemView.findViewById(R.id.tvSenderName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvChatTime = itemView.findViewById(R.id.tvChatTime);
            ivProfile = itemView.findViewById(R.id.ivProfile);
            cardChat = itemView.findViewById(R.id.cardChat);
        }
    }
}
