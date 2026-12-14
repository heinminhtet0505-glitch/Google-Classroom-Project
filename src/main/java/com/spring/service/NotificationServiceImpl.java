package com.spring.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.dto.NotificationDTO;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.NotificationEntity;
import com.spring.entity.UserEntity;
import com.spring.mapper.NotificationMapper;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.NotificationRepository;
import com.spring.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final UserRepository userRepo;

    @Transactional
    @Override
    public Integer saveNotification(NotificationDTO dto) {
        return notificationRepo.saveNotification(NotificationMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<NotificationDTO> getAllNotifications() {
        return NotificationMapper.toDTOList(notificationRepo.getAllNotifications());
    }

    @Transactional(readOnly = true)
    @Override
    public NotificationDTO getByNotificationId(Integer id) {
        return NotificationMapper.toDTO(notificationRepo.getByNotificationId(id));
    }

    @Transactional
    @Override
    public Integer updateNotification(NotificationDTO dto) {
        return notificationRepo.updateNotification(NotificationMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteNotification(Integer id) {
        notificationRepo.deleteNotification(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<NotificationDTO> getNotificationsByUserId(Integer userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return NotificationMapper.toDTOList(notificationRepo.getNotificationsByUserId(userId));
    }

    @Transactional(readOnly = true)
    @Override
    public long countUnreadByUserId(Integer userId) {
        return notificationRepo.countUnreadByUserId(userId);
    }

    @Transactional
    @Override
    public void notifyUser(Integer userId, String title, String message) {
        if (userId == null) {
            return;
        }
        NotificationDTO dto = new NotificationDTO();
        dto.setUserId(userId);
        dto.setTitle(title);
        dto.setMessage(message);
        dto.setIsRead(false);
        dto.setCreatedAt(LocalDateTime.now());
        notificationRepo.saveNotification(NotificationMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void notifyClassroomStudents(Integer classroomId, String title, String message) {
        if (classroomId == null) {
            return;
        }
        List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByClassroomId(classroomId);
        if (enrollments == null) {
            return;
        }
        for (EnrollmentEntity enrollment : enrollments) {
            if (EnrollmentEntity.isApproved(enrollment) && enrollment.getStudent() != null && enrollment.getStudent().getId() != null) {
                notifyUser(enrollment.getStudent().getId(), title, message);
            }
        }
    }

    @Transactional
    @Override
    public void notifyAdmins(String title, String message) {
        List<UserEntity> admins = userRepo.getUsersByRole("ADMIN");
        if (admins == null) {
            return;
        }
        for (UserEntity admin : admins) {
            if (admin != null && admin.getId() != null) {
                notifyUser(admin.getId(), title, message);
            }
        }
    }

    @Transactional
    @Override
    public void markAsRead(Integer notificationId, Integer userId) {
        if (notificationId == null || userId == null) {
            return;
        }
        NotificationEntity entity = notificationRepo.getByNotificationId(notificationId);
        if (entity != null && entity.getUser() != null && userId.equals(entity.getUser().getId())) {
            entity.setIsRead(true);
            notificationRepo.updateNotification(entity);
        }
    }

    @Transactional
    @Override
    public void markAllAsRead(Integer userId) {
        if (userId == null) {
            return;
        }
        notificationRepo.markAllAsReadByUserId(userId);
    }

    @Transactional
    @Override
    public void deleteForUser(Integer notificationId, Integer userId) {
        if (notificationId == null || userId == null) {
            return;
        }
        NotificationEntity entity = notificationRepo.getByNotificationId(notificationId);
        if (entity != null && entity.getUser() != null && userId.equals(entity.getUser().getId())) {
            notificationRepo.deleteNotification(notificationId);
        }
    }
}
