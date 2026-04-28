package com.example.barcelonastore.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.UserDao;
import com.example.barcelonastore.data.entity.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

import androidx.annotation.NonNull;

public class UserRepository {
    private final UserDao userDao;
    private final DatabaseReference firebaseUserRef;

    public UserRepository(Context context) {
        userDao = AppDatabase.getDatabase(context).userDao();
        firebaseUserRef = FirebaseDatabase.getInstance().getReference("users");
    }

    public void insert(User user, UserCallback callback) {
        updateUser(user, callback);
    }

    public void updateUser(User user, UserCallback callback) {
        // 1. Save to local Room first (reliable offline)
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.insert(user);
            
            // 2. Sync with Firebase
            firebaseUserRef.child(user.getUsername()).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e("FIREBASE_SYNC", "User sync failed: " + e.getMessage());
                    if (callback != null) callback.onError("Remote sync failed: " + e.getMessage());
                });
        });
    }

    public void updatePassword(String username, String newPassword, UserCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = userDao.getUserByUsername(username);
            if (user != null) {
                user.setPassword(newPassword);
                updateUser(user, callback);
            } else {
                if (callback != null) callback.onError("User not found");
            }
        });
    }

    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    public void syncFromFirebase() {
        firebaseUserRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    for (DataSnapshot data : snapshot.getChildren()) {
                        User user = data.getValue(User.class);
                        if (user != null && user.getUsername() != null && user.getPassword() != null && user.getFullName() != null && user.getRole() != null) {
                            userDao.insert(user);
                        }
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("UserRepository", "Sync failed: " + error.getMessage());
            }
        });
    }

    public List<User> searchUsers(String query) {
        return userDao.searchUsers(query);
    }

    public androidx.lifecycle.LiveData<List<User>> getUsersByRole(String role) {
        return userDao.getUsersByRole(role);
    }

    public User getUserByUid(String uid) {
        return userDao.getUserByUid(uid);
    }

    public interface UserCallback {
        void onSuccess();
        void onError(String error);
    }
}
