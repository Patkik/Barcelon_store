package com.example.barcelonastore.ui.viewmodel;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.entity.Message;
import com.example.barcelonastore.data.entity.User;
import com.example.barcelonastore.data.repository.ChatRepository;
import com.example.barcelonastore.data.repository.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ChatViewModel extends ViewModel {
    private final ChatRepository repository;
    private final UserRepository userRepository;
    private final MutableLiveData<List<Message>> _messages = new MutableLiveData<>();
    public LiveData<List<Message>> messages = _messages;
    
    private ListenerRegistration messageListener;

    @Inject
    public ChatViewModel(ChatRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public String getCurrentUserId() {
        return repository.getCurrentUserId();
    }

    public void sendMessage(String receiverId, String text) {
        repository.sendMessage(receiverId, text);
    }

    public void listenForMessages(String otherUserId) {
        if (messageListener != null) {
            messageListener.remove();
        }

        Query query = repository.getMessagesQuery(otherUserId);
        if (query == null) return;

        messageListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e("ChatViewModel", "Listen failed.", error);
                return;
            }

            if (value != null) {
                List<Message> allMessages = value.toObjects(Message.class);
                List<Message> chatMessages = new ArrayList<>();
                String currentUserId = getCurrentUserId();
                
                for (Message msg : allMessages) {
                    if ((msg.getSenderId().equals(currentUserId) && msg.getReceiverId().equals(otherUserId)) ||
                        (msg.getSenderId().equals(otherUserId) && msg.getReceiverId().equals(currentUserId))) {
                        chatMessages.add(msg);
                    }
                }
                _messages.setValue(chatMessages);
            }
        });
    }

    public void listenForRecentChats() {
        if (messageListener != null) {
            messageListener.remove();
        }

        Query query = repository.getMessagesQuery(null);
        if (query == null) return;

        messageListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e("ChatViewModel", "Listen failed.", error);
                return;
            }

            if (value != null) {
                List<Message> allMessages = value.toObjects(Message.class);
                _messages.setValue(allMessages);
            }
        });
    }

    public User getUserByUid(String uid) {
        return userRepository.getUserByUid(uid);
    }

    public User getUserByUsername(String username) {
        return userRepository.getUserByUsername(username);
    }

    public LiveData<List<User>> searchUsers(String query) {
        MutableLiveData<List<User>> users = new MutableLiveData<>();
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<User> foundUsers = userRepository.searchUsers(query);
            users.postValue(foundUsers);
        });
        return users;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (messageListener != null) {
            messageListener.remove();
        }
    }
}
