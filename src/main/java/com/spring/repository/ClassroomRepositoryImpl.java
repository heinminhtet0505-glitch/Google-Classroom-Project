package com.spring.repository;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.ClassroomEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class ClassroomRepositoryImpl implements ClassroomRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveClassroom(ClassroomEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<ClassroomEntity> getAllClassrooms() {
        return getSession().createQuery("from ClassroomEntity", ClassroomEntity.class).getResultList();
    }

    @Override
    public ClassroomEntity getByClassroomId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(ClassroomEntity.class, id);
    }

    @Override
    public Integer updateClassroom(ClassroomEntity entity) {
        ClassroomEntity updatedEntity = (ClassroomEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteClassroom(Integer id) {
        if (id == null) {
            return;
        }
        ClassroomEntity entity = getSession().get(ClassroomEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public ClassroomEntity getByClassCode(String classCode) {
        if (classCode == null || classCode.trim().isEmpty()) {
            return null;
        }
        return getSession().createQuery("from ClassroomEntity where classCode = :classCode", ClassroomEntity.class)
                .setParameter("classCode", classCode.trim())
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<ClassroomEntity> getClassroomsByTeacherId(Integer teacherId) {
        if (teacherId == null) {
            return java.util.Collections.emptyList();
        }
        return getSession().createQuery("from ClassroomEntity where teacher.id = :teacherId", ClassroomEntity.class)
                .setParameter("teacherId", teacherId)
                .getResultList();
    }
}
