package com.spring.service;

import java.util.Collection;
import java.util.List;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;

public interface GradeService {

    public Integer saveGrade(GradeDTO dto);

    public List<GradeDTO> getAllGrades();

    public GradeDTO getByGradeId(Integer id);

    public Integer updateGrade(GradeDTO dto);

    public void deleteGrade(Integer id);

    public GradeDTO getBySubmissionId(Integer submissionId);

    public List<GradeDTO> getGradesByStudentId(Integer studentId);

    public List<GradeDTO> getGradesByClassroomIds(Collection<Integer> classroomIds);

    public List<GradeDTO> getGradesForUser(UserDTO user, Integer classroomId);

    public List<SubmissionDTO> getPendingSubmissionsForUser(UserDTO user, Integer classroomId, List<GradeDTO> visibleGrades);

    public boolean isTeacherAllowedToGrade(SubmissionDTO submission, Integer teacherId);

    public List<SubmissionDTO> getTeacherGradeableSubmissions(Integer teacherId);

    public void saveOrUpdateGrade(GradeDTO dto, UserDTO teacher);

    public void deleteGradeAuthorized(Integer gradeId, Integer teacherId);
}
