package com.spring.service;

import java.util.List;
import com.spring.dto.NotificationDTO;

public interface NotificationService {

    public Integer saveNotification(NotificationDTO dto);

    public List<NotificationDTO> getAllNotifications();

    public NotificationDTO getByNotificationId(Integer id);

    public Integer updateNotification(NotificationDTO dto);

    public void deleteNotification(Integer id);

    public List<NotificationDTO> getNotificationsByUserId(Integer userId);

    public long countUnreadByUserId(Integer userId);

    public void notifyUser(Integer userId, String title, String message);

    public void notifyClassroomStudents(Integer classroomId, String title, String message);

    public void notifyAdmins(String title, String message);

    public void markAsRead(Integer notificationId, Integer userId);

    public void markAllAsRead(Integer userId);

    public void deleteForUser(Integer notificationId, Integer userId);
}
