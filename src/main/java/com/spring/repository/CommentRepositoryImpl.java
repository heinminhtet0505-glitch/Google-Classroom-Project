package com.spring.repository;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.CommentEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class CommentRepositoryImpl implements CommentRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveComment(CommentEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<CommentEntity> getAllComments() {
        return getSession().createQuery("from CommentEntity", CommentEntity.class).getResultList();
    }

    @Override
    public CommentEntity getByCommentId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(CommentEntity.class, id);
    }

    @Override
    public Integer updateComment(CommentEntity entity) {
        CommentEntity updatedEntity = (CommentEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteComment(Integer id) {
        if (id == null) {
            return;
        }
        CommentEntity entity = getSession().get(CommentEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<CommentEntity> getCommentsByAnnouncementId(Integer announcementId) {
        if (announcementId == null) {
            return java.util.Collections.emptyList();
        }
        return getSession().createQuery("from CommentEntity where announcement.id = :announcementId order by createdAt asc", CommentEntity.class)
                .setParameter("announcementId", announcementId)
                .getResultList();
    }
}
