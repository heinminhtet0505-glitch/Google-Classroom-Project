package com.spring.repository;

import java.util.List;
import com.spring.entity.NotificationEntity;

public interface NotificationRepository {
    Integer saveNotification(NotificationEntity entity);
    List<NotificationEntity> getAllNotifications();
    NotificationEntity getByNotificationId(Integer id);
    Integer updateNotification(NotificationEntity entity);
    void deleteNotification(Integer id);
    List<NotificationEntity> getNotificationsByUserId(Integer userId);
    void markAllAsReadByUserId(Integer userId);
    long countUnreadByUserId(Integer userId);
}
