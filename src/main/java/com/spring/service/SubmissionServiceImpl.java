package com.spring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.config.UrlUtils;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.mapper.AssignmentMapper;
import com.spring.mapper.GradeMapper;
import com.spring.mapper.SubmissionMapper;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepo;
    private final AssignmentRepository assignmentRepo;
    private final GradeRepository gradeRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final ClassroomRepository classroomRepo;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveSubmission(SubmissionDTO dto) {
        return submissionRepo.saveSubmission(SubmissionMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getAllSubmissions() {
        return SubmissionMapper.toDTOList(submissionRepo.getAllSubmissions());
    }

    @Transactional(readOnly = true)
    @Override
    public SubmissionDTO getBySubmissionId(Integer id) {
        return SubmissionMapper.toDTO(submissionRepo.getBySubmissionId(id));
    }

    @Transactional
    @Override
    public Integer updateSubmission(SubmissionDTO dto) {
        return submissionRepo.updateSubmission(SubmissionMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteSubmission(Integer id) {
        submissionRepo.deleteSubmission(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getSubmissionsByAssignmentId(Integer assignmentId) {
        return SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByAssignmentId(assignmentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getSubmissionsByStudentId(Integer studentId) {
        return SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByStudentId(studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public SubmissionDTO getByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        return SubmissionMapper.toDTO(submissionRepo.getByAssignmentAndStudent(assignmentId, studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getSubmissionsByClassroomIds(Collection<Integer> classroomIds) {
        return SubmissionMapper.toDTOList(submissionRepo.getSubmissionsByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<SubmissionDTO> getSubmissionsForUser(UserDTO user, Integer assignmentId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if ("STUDENT".equals(role)) {
            List<SubmissionDTO> studentSubs = getSubmissionsByStudentId(user.getId());
            if (assignmentId == null) {
                return studentSubs;
            }
            List<SubmissionDTO> filtered = new ArrayList<>();
            for (SubmissionDTO s : studentSubs) {
                if (s != null && assignmentId.equals(s.getAssignmentId())) {
                    filtered.add(s);
                }
            }
            return filtered;
        }

        if ("ADMIN".equals(role)) {
            if (assignmentId != null) {
                return getSubmissionsByAssignmentId(assignmentId);
            }
            return getAllSubmissions();
        }

        Set<Integer> teachingClassIds = getTeacherClassIds(user.getId());
        if (assignmentId != null) {
            AssignmentEntity assignment = assignmentRepo.getByAssignmentId(assignmentId);
            if (assignment != null && assignment.getClassroom() != null
                    && !teachingClassIds.contains(assignment.getClassroom().getId())) {
                throw new IllegalStateException("Access denied.");
            }
            return getSubmissionsByAssignmentId(assignmentId);
        }
        return getSubmissionsByClassroomIds(teachingClassIds);
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentDTO> getFilterAssignmentsForUser(UserDTO user) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if ("ADMIN".equals(role)) {
            return AssignmentMapper.toDTOList(assignmentRepo.getAllAssignments());
        }
        if ("STUDENT".equals(role)) {
            Set<Integer> enrolledClassIds = getEnrolledClassIds(user.getId());
            List<AssignmentDTO> all = AssignmentMapper.toDTOList(assignmentRepo.getAssignmentsByClassroomIds(enrolledClassIds));
            List<AssignmentDTO> published = new ArrayList<>();
            for (AssignmentDTO a : all) {
                if (a != null && !"DRAFT".equalsIgnoreCase(a.getStatus())) {
                    published.add(a);
                }
            }
            return published;
        }
        return AssignmentMapper.toDTOList(assignmentRepo.getAssignmentsByClassroomIds(getTeacherClassIds(user.getId())));
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Integer, GradeDTO> buildGradeMap(List<SubmissionDTO> submissions) {
        Map<Integer, GradeDTO> gradeMap = new HashMap<>();
        if (submissions == null || submissions.isEmpty()) {
            return gradeMap;
        }
        for (SubmissionDTO s : submissions) {
            if (s != null && s.getId() != null) {
                GradeDTO g = GradeMapper.toDTO(gradeRepo.getBySubmissionId(s.getId()));
                if (g != null) {
                    gradeMap.put(s.getId(), g);
                }
            }
        }
        return gradeMap;
    }

    @Override
    public boolean isPastDue(AssignmentDTO assignment) {
        return assignment != null && assignment.getDueDate() != null
                && assignment.getDueDate().isBefore(LocalDateTime.now());
    }

    @Override
    public boolean isLateBlocked(AssignmentDTO assignment) {
        return isPastDue(assignment) && assignment != null
                && "BLOCK_LATE".equalsIgnoreCase(assignment.getLatePolicy());
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isStudentEnrolled(Integer studentId, Integer classroomId) {
        if (studentId == null || classroomId == null) {
            return false;
        }
        return EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, studentId));
    }

    @Transactional
    @Override
    public void submitWork(SubmissionDTO obj, UserDTO student) {
        if (student == null || student.getId() == null) {
            throw new IllegalStateException("Session expired.");
        }
        if (!"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new SecurityException("Access denied.");
        }
        if (obj == null || obj.getAssignmentId() == null) {
            throw new IllegalArgumentException("Please select an assignment to submit.");
        }

        AssignmentEntity assignmentEntity = assignmentRepo.getByAssignmentId(obj.getAssignmentId());
        if (assignmentEntity == null) {
            throw new IllegalArgumentException("Selected assignment was not found.");
        }
        AssignmentDTO assignment = AssignmentMapper.toDTO(assignmentEntity);

        if (assignment.getClassroomId() == null
                || !EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(assignment.getClassroomId(), student.getId()))) {
            throw new SecurityException("Access denied.");
        }
        if ("DRAFT".equalsIgnoreCase(assignment.getStatus())) {
            throw new SecurityException("Access denied.");
        }

        SubmissionEntity existing = submissionRepo.getByAssignmentAndStudent(assignment.getId(), student.getId());
        if (existing != null && gradeRepo.getBySubmissionId(existing.getId()) != null) {
            throw new IllegalStateException("This submission has already been graded and cannot be edited or resubmitted.");
        }
        if (isLateBlocked(assignment)) {
            throw new IllegalStateException("Submission closed: the deadline has passed and late submissions are not allowed for this assignment.");
        }

        String normalizedUrl = UrlUtils.normalizeUrl(obj.getFileUrl());
        String trimmedNotes = obj.getNotes() != null ? obj.getNotes().trim() : "";
        if ((normalizedUrl == null || normalizedUrl.isEmpty()) && trimmedNotes.isEmpty()) {
            throw new IllegalArgumentException("Please upload a file, provide a work link URL, or write an answer/note for your teacher.");
        }

        String cleanUrl = (normalizedUrl == null || normalizedUrl.isEmpty()) ? null : normalizedUrl;
        String cleanNotes = trimmedNotes.isEmpty() ? null : trimmedNotes;
        boolean isResubmit = (existing != null);
        boolean pastDue = isPastDue(assignment);
        String targetStatus = pastDue ? "LATE" : (isResubmit ? "RESUBMITTED" : "SUBMITTED");

        if (isResubmit) {
            existing.setFileUrl(cleanUrl);
            existing.setNotes(cleanNotes);
            existing.setSubmittedAt(LocalDateTime.now());
            existing.setStatus(targetStatus);
            submissionRepo.updateSubmission(existing);
        } else {
            obj.setId(null);
            obj.setAssignmentId(assignment.getId());
            obj.setStudentId(student.getId());
            obj.setStudentName(student.getName());
            obj.setFileUrl(cleanUrl);
            obj.setNotes(cleanNotes);
            obj.setSubmittedAt(LocalDateTime.now());
            obj.setStatus(targetStatus);
            submissionRepo.saveSubmission(SubmissionMapper.toEntity(obj));
        }

        ClassroomEntity classroom = assignmentEntity.getClassroom();
        if (classroom != null && classroom.getTeacher() != null && classroom.getTeacher().getId() != null) {
            notificationService.notifyUser(
                    classroom.getTeacher().getId(),
                    (isResubmit ? "Resubmitted: " : "New Submission: ") + assignment.getTitle(),
                    student.getName() + " submitted work in " + classroom.getClassName());
        }
    }

    @Transactional
    @Override
    public Integer deleteSubmissionAuthorized(Integer submissionId, UserDTO user) {
        if (user == null || user.getId() == null) {
            throw new SecurityException("Session expired.");
        }
        if (submissionId == null) {
            return null;
        }
        SubmissionEntity existing = submissionRepo.getBySubmissionId(submissionId);
        if (existing == null) {
            return null;
        }
        Integer assignmentId = existing.getAssignment() != null ? existing.getAssignment().getId() : null;
        Integer classroomId = (existing.getAssignment() != null && existing.getAssignment().getClassroom() != null)
                ? existing.getAssignment().getClassroom().getId()
                : null;

        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            if (existing.getStudent() == null || !user.getId().equals(existing.getStudent().getId())) {
                throw new SecurityException("Access denied.");
            }
            if (gradeRepo.getBySubmissionId(submissionId) != null) {
                throw new IllegalStateException("already_graded");
            }
            AssignmentDTO assignment = AssignmentMapper.toDTO(existing.getAssignment());
            if (isLateBlocked(assignment)) {
                throw new IllegalStateException("deadline_closed");
            }
            submissionRepo.deleteSubmission(submissionId);
            return assignmentId;
        }

        ClassroomEntity classroom = classroomId != null ? classroomRepo.getByClassroomId(classroomId) : null;
        if ("TEACHER".equalsIgnoreCase(user.getRole())
                && classroom != null && classroom.getTeacher() != null
                && user.getId().equals(classroom.getTeacher().getId())) {
            if (gradeRepo.getBySubmissionId(submissionId) != null) {
                throw new IllegalStateException("already_graded");
            }
            submissionRepo.deleteSubmission(submissionId);
            return assignmentId;
        }
        throw new SecurityException("Access denied.");
    }

    private Set<Integer> getTeacherClassIds(Integer teacherId) {
        Set<Integer> ids = new HashSet<>();
        List<ClassroomEntity> classes = classroomRepo.getClassroomsByTeacherId(teacherId);
        if (classes != null) {
            for (ClassroomEntity c : classes) {
                if (c != null && c.getId() != null) {
                    ids.add(c.getId());
                }
            }
        }
        return ids;
    }

    private Set<Integer> getEnrolledClassIds(Integer studentId) {
        Set<Integer> ids = new HashSet<>();
        List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByStudentId(studentId);
        if (enrollments != null) {
            for (EnrollmentEntity e : enrollments) {
                if (EnrollmentEntity.isApproved(e) && e.getClassroom() != null && e.getClassroom().getId() != null) {
                    ids.add(e.getClassroom().getId());
                }
            }
        }
        return ids;
    }
}
