package com.spring.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.UserDTO;

public interface EnrollmentService {

    public Integer saveEnrollment(EnrollmentDTO dto);

    public List<EnrollmentDTO> getAllEnrollments();

    public EnrollmentDTO getByEnrollmentId(Integer id);

    public Integer updateEnrollment(EnrollmentDTO dto);

    public void deleteEnrollment(Integer id);

    public List<EnrollmentDTO> getEnrollmentsByStudentId(Integer studentId);

    public List<EnrollmentDTO> getEnrollmentsByClassroomId(Integer classroomId);

    public List<EnrollmentDTO> getEnrollmentsByClassroomIds(Collection<Integer> classroomIds);

    public List<EnrollmentDTO> getPendingEnrollmentsByClassroomId(Integer classroomId);

    public List<EnrollmentDTO> getPendingEnrollmentsForTeacher(Integer teacherId);

    public Map<Integer, Integer> getPendingCountByClassroomForTeacher(Integer teacherId);

    public List<EnrollmentDTO> getStudentJoinRequests(Integer studentId);

    public Integer joinClass(String classCode, Integer studentId);

    public EnrollmentDTO approveEnrollment(Integer enrollmentId, Integer teacherId);

    public EnrollmentDTO rejectEnrollment(Integer enrollmentId, Integer teacherId);

    public void cancelJoinRequest(Integer enrollmentId, Integer studentId);

    public EnrollmentDTO getByClassroomAndStudent(Integer classroomId, Integer studentId);

    public List<EnrollmentDTO> getEnrollmentsForUser(UserDTO user, Integer classroomId);

    public List<UserDTO> getAvailableStudentsForClassroom(Integer classroomId);

    public EnrollmentDTO enrollStudentByTeacher(Integer classroomId, Integer studentId, String studentEmail, Integer teacherId);

    public Integer removeEnrollmentAuthorized(Integer enrollmentId, UserDTO currentUser);
}
