package com.example.barcelonastore.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.barcelonastore.data.entity.Notification;

import java.util.List;

@Dao
public interface NotificationDao {
    @Insert
    void insert(Notification notification);

    @Query("SELECT * FROM notifications WHERE receiverId = :receiverId OR receiverId = 'All' OR receiverId = :role ORDER BY timestamp DESC")
    LiveData<List<Notification>> getNotificationsForUser(String receiverId, String role);

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0 AND (receiverId = :receiverId OR receiverId = 'All' OR receiverId = :role)")
    void markAllAsReadForUser(String receiverId, String role);

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0 AND (receiverId = :receiverId OR receiverId = 'All' OR receiverId = :role)")
    LiveData<Integer> getUnreadCountForUser(String receiverId, String role);

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    LiveData<Integer> getUnreadCount();

    @Query("DELETE FROM notifications WHERE receiverId = :receiverId OR receiverId = 'All' OR receiverId = :role")
    void deleteAllForUser(String receiverId, String role);

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    LiveData<List<Notification>> getAllNotifications();

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    void markAllAsRead();

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    void markAsRead(int id);
}