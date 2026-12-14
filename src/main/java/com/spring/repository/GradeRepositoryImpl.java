package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.GradeEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class GradeRepositoryImpl implements GradeRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveGrade(GradeEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<GradeEntity> getAllGrades() {
        return getSession().createQuery("from GradeEntity order by gradedAt desc", GradeEntity.class).getResultList();
    }

    @Override
    public GradeEntity getByGradeId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(GradeEntity.class, id);
    }

    @Override
    public Integer updateGrade(GradeEntity entity) {
        GradeEntity updatedEntity = (GradeEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteGrade(Integer id) {
        if (id == null) {
            return;
        }
        GradeEntity entity = getSession().get(GradeEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public GradeEntity getBySubmissionId(Integer submissionId) {
        if (submissionId == null) {
            return null;
        }
        return getSession().createQuery("from GradeEntity where submission.id = :submissionId", GradeEntity.class)
                .setParameter("submissionId", submissionId)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<GradeEntity> getGradesByStudentId(Integer studentId) {
        if (studentId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from GradeEntity where submission.student.id = :studentId order by gradedAt desc", GradeEntity.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    @Override
    public List<GradeEntity> getGradesByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from GradeEntity where submission.assignment.classroom.id in (:classroomIds) order by gradedAt desc", GradeEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .getResultList();
    }
}
