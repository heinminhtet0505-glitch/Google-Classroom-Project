package com.spring.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.GradeEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.mapper.GradeMapper;
import com.spring.mapper.SubmissionMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepo;
    private final SubmissionRepository submissionRepo;
    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveGrade(GradeDTO dto) {
        return gradeRepo.saveGrade(GradeMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<GradeDTO> getAllGrades() {
        return GradeMapper.toDTOList(gradeRepo.getAllGrades());
    }

    @Transactional(readOnly = true)
    @Override
    public GradeDTO getByGradeId(Integer id) {
        return GradeMapper.toDTO(gradeRepo.getByGradeId(id));
    }

    @Transactional
    @Override
    public Integer updateGrade(GradeDTO dto) {
        return gradeRepo.updateGrade(GradeMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteGrade(Integer id) {
        gradeRepo.deleteGrade(id);
    }

    @Transactional(readOnly = true)
    @Override
    public GradeDTO getBySubmissionId(Integer submissionId) {
        return GradeMapper.toDTO(gradeRepo.getBySubmissionId(submissionId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<GradeDTO> getGradesByStudentId(Integer studentId) {
        return GradeMapper.toDTOList(gradeRepo.getGradesByStudentId(studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<GradeDTO> getGradesByClassroomIds(Collection<Integer> classroomIds) {
        return GradeMapper.toDTOList(gradeRepo.getGradesByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<GradeDTO> getGradesForUser(UserDTO user, Integer classroomId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        Set<Integer> allowedClassIds = getAllowedClassIds(user, role);
        if (classroomId != null && !"ADMIN".equals(role) && !allowedClassIds.contains(classroomId)) {
            throw new SecurityException("Access denied.");
        }

        List<GradeDTO> raw;
        if ("STUDENT".equals(role)) {
            raw = getGradesByStudentId(user.getId());
        } else if ("ADMIN".equals(role)) {
            raw = classroomId != null
                    ? getGradesByClassroomIds(Collections.singletonList(classroomId))
                    : getAllGrades();
        } else {
            Collection<Integer> scope = classroomId != null ? Collections.singletonList(classroomId) : allowedClassIds;
            raw = getGradesByClassroomIds(scope);
        }

        if (classroomId == null) {
            return raw;
        }
        List<GradeDTO> filtered = new ArrayList<>();
        for (GradeDTO g : raw) {
            if (g != null && classroomId.equals(g.getClassroomId())) {
                filtered.add(g);
            }
        }
        return filtered;
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getPendingSubmissionsForUser(UserDTO user, Integer classroomId, List<GradeDTO> visibleGrades) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        Set<Integer> gradedSubmissionIds = new HashSet<>();
        if (visibleGrades != null) {
            for (GradeDTO g : visibleGrades) {
                if (g != null && g.getSubmissionId() != null) {
                    gradedSubmissionIds.add(g.getSubmissionId());
                }
            }
        }

        List<SubmissionDTO> candidates;
        if ("STUDENT".equals(role)) {
            candidates = SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByStudentId(user.getId()));
        } else if ("ADMIN".equals(role)) {
            candidates = classroomId != null
                    ? SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByClassroomIds(Collections.singletonList(classroomId)))
                    : SubmissionMapper.toDTOList(submissionRepo.getAllSubmissions());
        } else {
            Set<Integer> teacherClassIds = getAllowedClassIds(user, role);
            Collection<Integer> scope = classroomId != null ? Collections.singletonList(classroomId) : teacherClassIds;
            candidates = SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByClassroomIds(scope));
        }

        List<SubmissionDTO> pending = new ArrayList<>();
        for (SubmissionDTO s : candidates) {
            if (s == null || s.getId() == null) {
                continue;
            }
            if (gradedSubmissionIds.contains(s.getId())) {
                continue;
            }
            if (gradeRepo.getBySubmissionId(s.getId()) != null) {
                continue;
            }
            if (classroomId != null && !classroomId.equals(s.getClassroomId())) {
                continue;
            }
            pending.add(s);
        }
        return pending;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isTeacherAllowedToGrade(SubmissionDTO submission, Integer teacherId) {
        if (submission == null || submission.getClassroomId() == null || submission.getStudentId() == null || teacherId == null) {
            return false;
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(submission.getClassroomId());
        if (classroom == null || classroom.getTeacher() == null || !teacherId.equals(classroom.getTeacher().getId())) {
            return false;
        }
        return EnrollmentEntity.isApproved(
                enrollmentRepo.getByClassroomAndStudent(submission.getClassroomId(), submission.getStudentId()));
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getTeacherGradeableSubmissions(Integer teacherId) {
        if (teacherId == null) {
            return Collections.emptyList();
        }
        List<ClassroomEntity> classes = classroomRepo.getClassroomsByTeacherId(teacherId);
        if (classes == null || classes.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Integer> teacherClassIds = new HashSet<>();
        for (ClassroomEntity c : classes) {
            if (c != null && c.getId() != null) {
                teacherClassIds.add(c.getId());
            }
        }
        List<SubmissionDTO> subs = SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByClassroomIds(teacherClassIds));
        List<SubmissionDTO> allowed = new ArrayList<>();
        for (SubmissionDTO s : subs) {
            if (s != null && s.getClassroomId() != null && s.getStudentId() != null
                    && EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(s.getClassroomId(), s.getStudentId()))) {
                allowed.add(s);
            }
        }
        return allowed;
    }

    @Transactional
    @Override
    public void saveOrUpdateGrade(GradeDTO dto, UserDTO teacher) {
        if (teacher == null || teacher.getId() == null) {
            throw new SecurityException("Session expired.");
        }
        if (!"TEACHER".equalsIgnoreCase(teacher.getRole())) {
            throw new SecurityException("Access denied.");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Grade details are required.");
        }

        if (dto.getId() != null) {
            GradeEntity existingById = gradeRepo.getByGradeId(dto.getId());
            GradeDTO existingDto = GradeMapper.toDTO(existingById);
            if (existingDto == null || existingDto.getClassroomId() == null
                    || !isClassroomOwnedByTeacher(existingDto.getClassroomId(), teacher.getId())) {
                throw new SecurityException("Access denied.");
            }
            if (dto.getSubmissionId() == null || !existingDto.getSubmissionId().equals(dto.getSubmissionId())) {
                dto.setSubmissionId(existingDto.getSubmissionId());
                throw new IllegalArgumentException("Cannot change the submission linked to an existing grade.");
            }
        }

        if (dto.getSubmissionId() == null || dto.getScore() == null || dto.getScore().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valid submission and non-negative score are required.");
        }

        SubmissionEntity submissionEntity = submissionRepo.getBySubmissionId(dto.getSubmissionId());
        SubmissionDTO targetSubmission = SubmissionMapper.toDTO(submissionEntity);
        if (targetSubmission == null || !isTeacherAllowedToGrade(targetSubmission, teacher.getId())) {
            throw new SecurityException("Access denied.");
        }

        int maxPoints = targetSubmission.getPoints() != null ? targetSubmission.getPoints() : 100;
        if (dto.getScore().compareTo(BigDecimal.valueOf(maxPoints)) > 0) {
            throw new IllegalArgumentException("Score cannot exceed maximum points (" + maxPoints + ").");
        }

        dto.setTeacherId(teacher.getId());
        dto.setTeacherName(teacher.getName());
        dto.setGradedAt(LocalDateTime.now());

        GradeEntity existingBySubmission = gradeRepo.getBySubmissionId(dto.getSubmissionId());
        if (existingBySubmission != null) {
            dto.setId(existingBySubmission.getId());
            dto.setSubmissionId(existingBySubmission.getSubmission().getId());
            gradeRepo.updateGrade(GradeMapper.toEntity(dto));
        } else {
            dto.setId(null);
            gradeRepo.saveGrade(GradeMapper.toEntity(dto));
        }

        if (targetSubmission.getStudentId() != null) {
            String pointsText = targetSubmission.getPoints() != null ? " / " + targetSubmission.getPoints() : "";
            String assignmentTitle = targetSubmission.getAssignmentTitle() != null ? targetSubmission.getAssignmentTitle() : "Work";
            notificationService.notifyUser(
                    targetSubmission.getStudentId(),
                    "Your assignment has been graded",
                    "Assignment: " + assignmentTitle + " • Score: " + dto.getScore() + pointsText);
        }
    }

    @Transactional
    @Override
    public void deleteGradeAuthorized(Integer gradeId, Integer teacherId) {
        if (gradeId == null || teacherId == null) {
            throw new SecurityException("Access denied.");
        }
        GradeDTO existing = GradeMapper.toDTO(gradeRepo.getByGradeId(gradeId));
        if (existing == null || existing.getClassroomId() == null
                || !isClassroomOwnedByTeacher(existing.getClassroomId(), teacherId)) {
            throw new SecurityException("Access denied.");
        }
        gradeRepo.deleteGrade(gradeId);
    }

    private boolean isClassroomOwnedByTeacher(Integer classroomId, Integer teacherId) {
        ClassroomEntity c = classroomRepo.getByClassroomId(classroomId);
        return c != null && c.getTeacher() != null && teacherId.equals(c.getTeacher().getId());
    }

    private Set<Integer> getAllowedClassIds(UserDTO user, String role) {
        Set<Integer> ids = new HashSet<>();
        if ("TEACHER".equals(role)) {
            List<ClassroomEntity> classes = classroomRepo.getClassroomsByTeacherId(user.getId());
            if (classes != null) {
                for (ClassroomEntity c : classes) {
                    if (c != null && c.getId() != null) {
                        ids.add(c.getId());
                    }
                }
            }
        } else if ("STUDENT".equals(role)) {
            List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByStudentId(user.getId());
            if (enrollments != null) {
                for (EnrollmentEntity e : enrollments) {
                    if (EnrollmentEntity.isApproved(e) && e.getClassroom() != null && e.getClassroom().getId() != null) {
                        ids.add(e.getClassroom().getId());
                    }
                }
            }
        }
        return ids;
    }
}
