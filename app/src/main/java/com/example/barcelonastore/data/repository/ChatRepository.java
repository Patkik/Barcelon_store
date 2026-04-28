package com.example.barcelonastore.data.repository;

import android.util.Log;

import com.example.barcelonastore.data.entity.Message;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ChatRepository {
    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;
    private static final String COLLECTION_MESSAGES = "messages";

    @Inject
    public ChatRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.firestore = FirebaseFirestore.getInstance();
    }

    public String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public void sendMessage(String receiverId, String content) {
        String senderId = getCurrentUserId();
        if (senderId == null) return;

        Message message = new Message(senderId, receiverId, content, Timestamp.now());
        firestore.collection(COLLECTION_MESSAGES).add(message)
                .addOnFailureListener(e -> Log.e("ChatRepository", "Error sending message", e));
    }

    public Query getMessagesQuery(String otherUserId) {
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) return null;

        // Note: This requires a composite index in Firestore for best performance
        // if we want to filter by both sender and receiver in one go.
        // For simplicity, we fetch all messages where the current user is either sender or receiver,
        // then filter in memory if necessary, or use two queries.
        // A better way is to use a "chatId" or "participants" array.
        
        return firestore.collection(COLLECTION_MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING);
    }
}
