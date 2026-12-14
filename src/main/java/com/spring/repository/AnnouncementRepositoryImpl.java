package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.AnnouncementEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class AnnouncementRepositoryImpl implements AnnouncementRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveAnnouncement(AnnouncementEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<AnnouncementEntity> getAllAnnouncements() {
        return getSession().createQuery("from AnnouncementEntity order by createdAt desc", AnnouncementEntity.class).getResultList();
    }

    @Override
    public AnnouncementEntity getByAnnouncementId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(AnnouncementEntity.class, id);
    }

    @Override
    public Integer updateAnnouncement(AnnouncementEntity entity) {
        AnnouncementEntity updatedEntity = (AnnouncementEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteAnnouncement(Integer id) {
        if (id == null) {
            return;
        }
        AnnouncementEntity entity = getSession().get(AnnouncementEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<AnnouncementEntity> getAnnouncementsByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from AnnouncementEntity where classroom.id = :classroomId order by createdAt desc", AnnouncementEntity.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    @Override
    public List<AnnouncementEntity> getAnnouncementsByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from AnnouncementEntity where classroom.id in (:classroomIds) order by createdAt desc", AnnouncementEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .getResultList();
    }
}
