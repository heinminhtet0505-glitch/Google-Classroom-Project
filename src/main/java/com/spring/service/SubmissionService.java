package com.spring.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;

public interface SubmissionService {

    public Integer saveSubmission(SubmissionDTO dto);

    public List<SubmissionDTO> getAllSubmissions();

    public SubmissionDTO getBySubmissionId(Integer id);

    public Integer updateSubmission(SubmissionDTO dto);

    public void deleteSubmission(Integer id);

    public List<SubmissionDTO> getSubmissionsByAssignmentId(Integer assignmentId);

    public List<SubmissionDTO> getSubmissionsByStudentId(Integer studentId);

    public SubmissionDTO getByAssignmentAndStudent(Integer assignmentId, Integer studentId);

    public List<SubmissionDTO> getSubmissionsByClassroomIds(Collection<Integer> classroomIds);

    public List<SubmissionDTO> getSubmissionsForUser(UserDTO user, Integer assignmentId);

    public List<AssignmentDTO> getFilterAssignmentsForUser(UserDTO user);

    public Map<Integer, GradeDTO> buildGradeMap(List<SubmissionDTO> submissions);

    public boolean isPastDue(AssignmentDTO assignment);

    public boolean isLateBlocked(AssignmentDTO assignment);

    public boolean isStudentEnrolled(Integer studentId, Integer classroomId);

    public void submitWork(SubmissionDTO obj, UserDTO student);

    public Integer deleteSubmissionAuthorized(Integer submissionId, UserDTO user);
}
