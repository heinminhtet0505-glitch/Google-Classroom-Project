package com.spring.repository;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.TeacherInvitationEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class TeacherInvitationRepositoryImpl implements TeacherInvitationRepository {

    private final SessionFactory factory;

    private Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer save(TeacherInvitationEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public TeacherInvitationEntity getById(Integer id) {
        return getSession().get(TeacherInvitationEntity.class, id);
    }

    @Override
    public TeacherInvitationEntity getByInviteCode(String inviteCode) {
        if (inviteCode == null) {
            return null;
        }
        return getSession().createQuery(
                "from TeacherInvitationEntity where upper(inviteCode) = :code",
                TeacherInvitationEntity.class)
                .setParameter("code", inviteCode.trim().toUpperCase())
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<TeacherInvitationEntity> getAll() {
        return getSession().createQuery(
                "from TeacherInvitationEntity order by createdAt desc",
                TeacherInvitationEntity.class)
                .getResultList();
    }

    @Override
    public void update(TeacherInvitationEntity entity) {
        getSession().merge(entity);
    }

    @Override
    public void delete(Integer id) {
        TeacherInvitationEntity entity = getById(id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }
}
