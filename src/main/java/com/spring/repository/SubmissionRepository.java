package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.SubmissionEntity;

public interface SubmissionRepository {
    Integer saveSubmission(SubmissionEntity entity);
    List<SubmissionEntity> getAllSubmissions();
    SubmissionEntity getBySubmissionId(Integer id);
    Integer updateSubmission(SubmissionEntity entity);
    void deleteSubmission(Integer id);
    List<SubmissionEntity> getSubmissionsByAssignmentId(Integer assignmentId);
    List<SubmissionEntity> getSubmissionsByStudentId(Integer studentId);
    SubmissionEntity getByAssignmentAndStudent(Integer assignmentId, Integer studentId);
    List<SubmissionEntity> getSubmissionsByClassroomIds(Collection<Integer> classroomIds);
}
