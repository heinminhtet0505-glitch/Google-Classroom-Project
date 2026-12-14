package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.AssignmentEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class AssignmentRepositoryImpl implements AssignmentRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveAssignment(AssignmentEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<AssignmentEntity> getAllAssignments() {
        return getSession().createQuery("from AssignmentEntity order by id desc", AssignmentEntity.class).getResultList();
    }

    @Override
    public AssignmentEntity getByAssignmentId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(AssignmentEntity.class, id);
    }

    @Override
    public Integer updateAssignment(AssignmentEntity entity) {
        AssignmentEntity updatedEntity = (AssignmentEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteAssignment(Integer id) {
        if (id == null) {
            return;
        }
        AssignmentEntity entity = getSession().get(AssignmentEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<AssignmentEntity> getAssignmentsByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from AssignmentEntity where classroom.id = :classroomId order by id desc", AssignmentEntity.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    @Override
    public List<AssignmentEntity> getAssignmentsByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from AssignmentEntity where classroom.id in (:classroomIds) order by id desc", AssignmentEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .getResultList();
    }
}
