package com.example.barcelonastore.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.dao.NotificationDao;
import com.example.barcelonastore.data.entity.Notification;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class NotificationRepository {
    private final NotificationDao notificationDao;

    @Inject
    public NotificationRepository(Application application) {
        notificationDao = AppDatabase.getDatabase(application).notificationDao();
    }

    public void addNotification(String title, String message) {
        addNotification(title, message, "All");
    }

    public void addNotification(String title, String message, String receiverId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Notification notification = new Notification(
                title, 
                message, 
                System.currentTimeMillis(), 
                "system", 
                "System"
            );
            notification.setReceiverId(receiverId);
            notificationDao.insert(notification);
        });
    }

    public LiveData<List<Notification>> getNotificationsForUser(String userId, String role) {
        return notificationDao.getNotificationsForUser(userId, role);
    }

    public void markAllAsReadForUser(String userId, String role) {
        AppDatabase.databaseWriteExecutor.execute(() -> notificationDao.markAllAsReadForUser(userId, role));
    }

    public LiveData<Integer> getUnreadCountForUser(String userId, String role) {
        return notificationDao.getUnreadCountForUser(userId, role);
    }

    public void deleteAllForUser(String userId, String role) {
        AppDatabase.databaseWriteExecutor.execute(() -> notificationDao.deleteAllForUser(userId, role));
    }

    public LiveData<List<Notification>> getAllNotifications() {
        return notificationDao.getAllNotifications();
    }

    public void markAllAsRead() {
        AppDatabase.databaseWriteExecutor.execute(notificationDao::markAllAsRead);
    }
}