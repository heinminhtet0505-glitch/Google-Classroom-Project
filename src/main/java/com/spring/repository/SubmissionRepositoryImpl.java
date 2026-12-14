package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.SubmissionEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class SubmissionRepositoryImpl implements SubmissionRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveSubmission(SubmissionEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<SubmissionEntity> getAllSubmissions() {
        return getSession().createQuery("from SubmissionEntity order by submittedAt desc", SubmissionEntity.class).getResultList();
    }

    @Override
    public SubmissionEntity getBySubmissionId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(SubmissionEntity.class, id);
    }

    @Override
    public Integer updateSubmission(SubmissionEntity entity) {
        SubmissionEntity updatedEntity = (SubmissionEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteSubmission(Integer id) {
        if (id == null) {
            return;
        }
        SubmissionEntity entity = getSession().get(SubmissionEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<SubmissionEntity> getSubmissionsByAssignmentId(Integer assignmentId) {
        if (assignmentId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from SubmissionEntity where assignment.id = :assignmentId order by submittedAt desc", SubmissionEntity.class)
                .setParameter("assignmentId", assignmentId)
                .getResultList();
    }

    @Override
    public List<SubmissionEntity> getSubmissionsByStudentId(Integer studentId) {
        if (studentId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from SubmissionEntity where student.id = :studentId order by submittedAt desc", SubmissionEntity.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    @Override
    public SubmissionEntity getByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) {
            return null;
        }
        return getSession().createQuery("from SubmissionEntity where assignment.id = :assignmentId and student.id = :studentId", SubmissionEntity.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<SubmissionEntity> getSubmissionsByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from SubmissionEntity where assignment.classroom.id in (:classroomIds) order by submittedAt desc", SubmissionEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .getResultList();
    }
}
