package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.EnrollmentEntity;

public interface EnrollmentRepository {
    Integer saveEnrollment(EnrollmentEntity entity);
    List<EnrollmentEntity> getAllEnrollments();
    EnrollmentEntity getByEnrollmentId(Integer id);
    Integer updateEnrollment(EnrollmentEntity entity);
    void deleteEnrollment(Integer id);
    List<EnrollmentEntity> getEnrollmentsByStudentId(Integer studentId);
    List<EnrollmentEntity> getEnrollmentsByStudentIdAndStatus(Integer studentId, String status);
    List<EnrollmentEntity> getEnrollmentsByClassroomId(Integer classroomId);
    List<EnrollmentEntity> getEnrollmentsByClassroomIdAndStatus(Integer classroomId, String status);
    List<EnrollmentEntity> getEnrollmentsByClassroomIds(Collection<Integer> classroomIds);
    List<EnrollmentEntity> getEnrollmentsByClassroomIdsAndStatus(Collection<Integer> classroomIds, String status);
    EnrollmentEntity getByClassroomAndStudent(Integer classroomId, Integer studentId);
}
