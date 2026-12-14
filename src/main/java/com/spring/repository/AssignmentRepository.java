package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.AssignmentEntity;

public interface AssignmentRepository {
    Integer saveAssignment(AssignmentEntity entity);
    List<AssignmentEntity> getAllAssignments();
    AssignmentEntity getByAssignmentId(Integer id);
    Integer updateAssignment(AssignmentEntity entity);
    void deleteAssignment(Integer id);
    List<AssignmentEntity> getAssignmentsByClassroomId(Integer classroomId);
    List<AssignmentEntity> getAssignmentsByClassroomIds(Collection<Integer> classroomIds);
}
