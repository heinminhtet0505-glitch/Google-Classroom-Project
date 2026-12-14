package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.GradeEntity;

public interface GradeRepository {
    Integer saveGrade(GradeEntity entity);
    List<GradeEntity> getAllGrades();
    GradeEntity getByGradeId(Integer id);
    Integer updateGrade(GradeEntity entity);
    void deleteGrade(Integer id);
    GradeEntity getBySubmissionId(Integer submissionId);
    List<GradeEntity> getGradesByStudentId(Integer studentId);
    List<GradeEntity> getGradesByClassroomIds(Collection<Integer> classroomIds);
}
