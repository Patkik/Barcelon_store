package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import androidx.room.OnConflictStrategy;

import com.example.barcelonastore.data.entity.User;

import java.util.List;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    User getUserByUid(String uid);

    @Query("UPDATE users SET password = :newPassword WHERE username = :username")
    void updatePassword(String username, String newPassword);

    @Query("SELECT * FROM users WHERE fullName LIKE '%' || :query || '%' OR username LIKE '%' || :query || '%'")
    List<User> searchUsers(String query);

    @Query("UPDATE users SET fcmToken = :token WHERE username = :username")
    void updateFcmToken(String username, String token);

    @Query("SELECT * FROM users WHERE role = :role")
    androidx.lifecycle.LiveData<List<com.example.barcelonastore.data.entity.User>> getUsersByRole(String role);

    @Query("SELECT * FROM users WHERE role = 'Supplier' AND companyName = :companyName LIMIT 1")
    User getSupplierUserByCompanyName(String companyName);
}
