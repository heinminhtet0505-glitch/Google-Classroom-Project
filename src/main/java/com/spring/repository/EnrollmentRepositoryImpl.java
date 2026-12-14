package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.EnrollmentEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class EnrollmentRepositoryImpl implements EnrollmentRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveEnrollment(EnrollmentEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<EnrollmentEntity> getAllEnrollments() {
        return getSession().createQuery("from EnrollmentEntity order by joinedAt desc", EnrollmentEntity.class).getResultList();
    }

    @Override
    public EnrollmentEntity getByEnrollmentId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(EnrollmentEntity.class, id);
    }

    @Override
    public Integer updateEnrollment(EnrollmentEntity entity) {
        EnrollmentEntity updatedEntity = (EnrollmentEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteEnrollment(Integer id) {
        if (id == null) {
            return;
        }
        EnrollmentEntity entity = getSession().get(EnrollmentEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByStudentId(Integer studentId) {
        return getEnrollmentsByStudentIdAndStatus(studentId, EnrollmentEntity.STATUS_APPROVED);
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByStudentIdAndStatus(Integer studentId, String status) {
        if (studentId == null || status == null || status.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery(
                        "from EnrollmentEntity where student.id = :studentId and status = :status order by joinedAt desc",
                        EnrollmentEntity.class)
                .setParameter("studentId", studentId)
                .setParameter("status", status.trim().toUpperCase())
                .getResultList();
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByClassroomId(Integer classroomId) {
        return getEnrollmentsByClassroomIdAndStatus(classroomId, EnrollmentEntity.STATUS_APPROVED);
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByClassroomIdAndStatus(Integer classroomId, String status) {
        if (classroomId == null || status == null || status.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery(
                        "from EnrollmentEntity where classroom.id = :classroomId and status = :status order by joinedAt desc",
                        EnrollmentEntity.class)
                .setParameter("classroomId", classroomId)
                .setParameter("status", status.trim().toUpperCase())
                .getResultList();
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByClassroomIds(Collection<Integer> classroomIds) {
        return getEnrollmentsByClassroomIdsAndStatus(classroomIds, EnrollmentEntity.STATUS_APPROVED);
    }

    @Override
    public List<EnrollmentEntity> getEnrollmentsByClassroomIdsAndStatus(Collection<Integer> classroomIds, String status) {
        if (classroomIds == null || classroomIds.isEmpty() || status == null || status.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery(
                        "from EnrollmentEntity where classroom.id in (:classroomIds) and status = :status order by joinedAt desc",
                        EnrollmentEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .setParameter("status", status.trim().toUpperCase())
                .getResultList();
    }

    @Override
    public EnrollmentEntity getByClassroomAndStudent(Integer classroomId, Integer studentId) {
        if (classroomId == null || studentId == null) {
            return null;
        }
        return getSession().createQuery("from EnrollmentEntity where classroom.id = :classroomId and student.id = :studentId", EnrollmentEntity.class)
                .setParameter("classroomId", classroomId)
                .setParameter("studentId", studentId)
                .setMaxResults(1)
                .uniqueResult();
    }
}
