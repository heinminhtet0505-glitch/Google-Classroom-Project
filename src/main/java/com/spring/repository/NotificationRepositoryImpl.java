package com.spring.repository;

import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.NotificationEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveNotification(NotificationEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<NotificationEntity> getAllNotifications() {
        return getSession().createQuery("from NotificationEntity order by createdAt desc", NotificationEntity.class).getResultList();
    }

    @Override
    public NotificationEntity getByNotificationId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(NotificationEntity.class, id);
    }

    @Override
    public Integer updateNotification(NotificationEntity entity) {
        NotificationEntity updatedEntity = (NotificationEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteNotification(Integer id) {
        if (id == null) {
            return;
        }
        NotificationEntity entity = getSession().get(NotificationEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<NotificationEntity> getNotificationsByUserId(Integer userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from NotificationEntity where user.id = :userId order by createdAt desc", NotificationEntity.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public void markAllAsReadByUserId(Integer userId) {
        if (userId == null) {
            return;
        }
        getSession().createQuery("update NotificationEntity set isRead = true where user.id = :userId and (isRead = false or isRead is null)")
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public long countUnreadByUserId(Integer userId) {
        if (userId == null) {
            return 0L;
        }
        Long count = getSession().createQuery("select count(id) from NotificationEntity where user.id = :userId and (isRead = false or isRead is null)", Long.class)
                .setParameter("userId", userId)
                .uniqueResult();
        return count != null ? count : 0L;
    }
}
