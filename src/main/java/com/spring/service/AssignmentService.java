package com.spring.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.UserDTO;

public interface AssignmentService {

    public Integer saveAssignment(AssignmentDTO dto);

    public List<AssignmentDTO> getAllAssignments();

    public AssignmentDTO getByAssignmentId(Integer id);

    public Integer updateAssignment(AssignmentDTO dto);

    public void deleteAssignment(Integer id);

    public List<AssignmentDTO> getAssignmentsByClassroomId(Integer classroomId);

    public List<AssignmentDTO> getAssignmentsByClassroomIds(Collection<Integer> classroomIds);

    public List<AssignmentDTO> getAssignmentsForUser(UserDTO user, Integer classroomId);

    public Map<Integer, String> buildStatusMap(List<AssignmentDTO> assignments, UserDTO user);

    public Map<Integer, Integer> buildSubmissionCountMap(List<AssignmentDTO> assignments);

    public Integer createAssignmentForTeacher(AssignmentDTO dto, UserDTO teacher, String action);

    public void updateAssignmentForTeacher(AssignmentDTO dto, UserDTO teacher, String action);

    public void deleteAssignmentForTeacher(Integer assignmentId, UserDTO teacher);
}
