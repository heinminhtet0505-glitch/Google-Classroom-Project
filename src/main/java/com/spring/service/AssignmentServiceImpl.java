package com.spring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.config.UrlUtils;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.GradeEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.mapper.AssignmentMapper;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepo;
    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final SubmissionRepository submissionRepo;
    private final GradeRepository gradeRepo;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveAssignment(AssignmentDTO dto) {
        return assignmentRepo.saveAssignment(AssignmentMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentDTO> getAllAssignments() {
        return AssignmentMapper.toDTOList(assignmentRepo.getAllAssignments());
    }

    @Transactional(readOnly = true)
    @Override
    public AssignmentDTO getByAssignmentId(Integer id) {
        return AssignmentMapper.toDTO(assignmentRepo.getByAssignmentId(id));
    }

    @Transactional
    @Override
    public Integer updateAssignment(AssignmentDTO dto) {
        return assignmentRepo.updateAssignment(AssignmentMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteAssignment(Integer id) {
        deleteAssignmentWithDependencies(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentDTO> getAssignmentsByClassroomId(Integer classroomId) {
        return AssignmentMapper.toDTOList(assignmentRepo.getAssignmentsByClassroomId(classroomId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentDTO> getAssignmentsByClassroomIds(Collection<Integer> classroomIds) {
        return AssignmentMapper.toDTOList(assignmentRepo.getAssignmentsByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AssignmentDTO> getAssignmentsForUser(UserDTO user, Integer classroomId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        List<AssignmentDTO> list;

        if (classroomId != null) {
            ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
            if (classroom == null) {
                throw new IllegalArgumentException("Classroom not found.");
            }
            boolean allowed = "ADMIN".equals(role)
                    || ("TEACHER".equals(role) && classroom.getTeacher() != null && user.getId().equals(classroom.getTeacher().getId()))
                    || EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, user.getId()));
            if (!allowed) {
                throw new IllegalStateException("Access denied.");
            }
            list = getAssignmentsByClassroomId(classroomId);
        } else if ("ADMIN".equals(role)) {
            list = getAllAssignments();
        } else {
            List<Integer> allowedIds = new ArrayList<>();
            if ("TEACHER".equals(role)) {
                List<ClassroomEntity> classes = classroomRepo.getClassroomsByTeacherId(user.getId());
                if (classes != null) {
                    for (ClassroomEntity c : classes) {
                        if (c != null && c.getId() != null) {
                            allowedIds.add(c.getId());
                        }
                    }
                }
            } else {
                List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByStudentId(user.getId());
                if (enrollments != null) {
                    for (EnrollmentEntity e : enrollments) {
                        if (EnrollmentEntity.isApproved(e) && e.getClassroom() != null && e.getClassroom().getId() != null) {
                            allowedIds.add(e.getClassroom().getId());
                        }
                    }
                }
            }
            list = getAssignmentsByClassroomIds(allowedIds);
        }

        if ("STUDENT".equals(role)) {
            List<AssignmentDTO> publishedOnly = new ArrayList<>();
            for (AssignmentDTO a : list) {
                if (a != null && !"DRAFT".equalsIgnoreCase(a.getStatus())) {
                    publishedOnly.add(a);
                }
            }
            return publishedOnly;
        }
        return list;
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Integer, String> buildStatusMap(List<AssignmentDTO> assignments, UserDTO user) {
        Map<Integer, String> statusMap = new HashMap<>();
        if (assignments == null || assignments.isEmpty() || user == null || user.getId() == null) {
            return statusMap;
        }
        boolean isStudent = "STUDENT".equalsIgnoreCase(user.getRole());
        LocalDateTime now = LocalDateTime.now();

        for (AssignmentDTO a : assignments) {
            if (a == null || a.getId() == null) {
                continue;
            }
            if (isStudent) {
                SubmissionEntity sub = submissionRepo.getByAssignmentAndStudent(a.getId(), user.getId());
                if (sub != null) {
                    if (gradeRepo.getBySubmissionId(sub.getId()) != null) {
                        statusMap.put(a.getId(), "Graded");
                    } else if ("LATE".equalsIgnoreCase(sub.getStatus())) {
                        statusMap.put(a.getId(), "Late");
                    } else {
                        statusMap.put(a.getId(), "Submitted");
                    }
                } else if (a.getDueDate() != null && a.getDueDate().isBefore(now)) {
                    statusMap.put(a.getId(), "BLOCK_LATE".equalsIgnoreCase(a.getLatePolicy()) ? "Closed" : "Past Due");
                } else {
                    statusMap.put(a.getId(), "Upcoming");
                }
            } else {
                statusMap.put(a.getId(), (a.getDueDate() != null && a.getDueDate().isBefore(now)) ? "Closed" : "Active");
            }
        }
        return statusMap;
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Integer, Integer> buildSubmissionCountMap(List<AssignmentDTO> assignments) {
        Map<Integer, Integer> counts = new HashMap<>();
        if (assignments == null || assignments.isEmpty()) {
            return counts;
        }
        for (AssignmentDTO a : assignments) {
            if (a != null && a.getId() != null) {
                List<SubmissionEntity> subs = submissionRepo.getSubmissionsByAssignmentId(a.getId());
                counts.put(a.getId(), subs != null ? subs.size() : 0);
            }
        }
        return counts;
    }

    @Transactional
    @Override
    public Integer createAssignmentForTeacher(AssignmentDTO dto, UserDTO teacher, String action) {
        if (dto == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Assignment details are required.");
        }
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());
        if (dto.getAttachmentUrl() != null) {
            dto.setAttachmentUrl(UrlUtils.normalizeUrl(dto.getAttachmentUrl()));
        }
        boolean isDraft = "draft".equalsIgnoreCase(action);
        dto.setStatus(isDraft ? "DRAFT" : "POSTED");
        if (dto.getLatePolicy() == null || dto.getLatePolicy().trim().isEmpty()) {
            dto.setLatePolicy("ALLOW_LATE");
        }
        Integer id = assignmentRepo.saveAssignment(AssignmentMapper.toEntity(dto));
        if (!isDraft) {
            String dueText = dto.getDueDate() != null
                    ? "Due on " + dto.getDueDate().toString().replace("T", " ")
                    : "Points: " + dto.getPoints();
            notificationService.notifyClassroomStudents(
                    dto.getClassroomId(),
                    "New Assignment: " + dto.getTitle(),
                    dueText);
        }
        return id;
    }

    @Transactional
    @Override
    public void updateAssignmentForTeacher(AssignmentDTO dto, UserDTO teacher, String action) {
        if (dto == null || dto.getId() == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Assignment ID is required.");
        }
        AssignmentEntity existing = assignmentRepo.getByAssignmentId(dto.getId());
        if (existing == null || existing.getClassroom() == null) {
            throw new IllegalStateException("Access denied.");
        }
        verifyTeacherOwnsClassroom(existing.getClassroom().getId(), teacher.getId());
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());

        if (dto.getAttachmentUrl() != null) {
            dto.setAttachmentUrl(UrlUtils.normalizeUrl(dto.getAttachmentUrl()));
        } else {
            dto.setAttachmentUrl(existing.getAttachmentUrl());
        }
        boolean wasDraft = "DRAFT".equalsIgnoreCase(existing.getStatus());
        boolean isDraft = "draft".equalsIgnoreCase(action);
        dto.setStatus(isDraft ? "DRAFT" : "POSTED");
        if (dto.getLatePolicy() == null || dto.getLatePolicy().trim().isEmpty()) {
            dto.setLatePolicy(existing.getLatePolicy() != null ? existing.getLatePolicy() : "ALLOW_LATE");
        }
        assignmentRepo.updateAssignment(AssignmentMapper.toEntity(dto));

        if (wasDraft && !isDraft) {
            String dueText = dto.getDueDate() != null
                    ? "Due on " + dto.getDueDate().toString().replace("T", " ")
                    : "Points: " + dto.getPoints();
            notificationService.notifyClassroomStudents(
                    dto.getClassroomId(),
                    "New Assignment: " + dto.getTitle(),
                    dueText);
        }
    }

    @Transactional
    @Override
    public void deleteAssignmentForTeacher(Integer assignmentId, UserDTO teacher) {
        if (assignmentId == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Assignment ID is required.");
        }
        AssignmentEntity existing = assignmentRepo.getByAssignmentId(assignmentId);
        if (existing == null || existing.getClassroom() == null) {
            throw new IllegalStateException("Access denied.");
        }
        verifyTeacherOwnsClassroom(existing.getClassroom().getId(), teacher.getId());
        deleteAssignmentWithDependencies(assignmentId);
    }

    private void deleteAssignmentWithDependencies(Integer assignmentId) {
        if (assignmentId == null) {
            return;
        }
        List<SubmissionEntity> submissions = submissionRepo.getSubmissionsByAssignmentId(assignmentId);
        if (submissions != null) {
            for (SubmissionEntity sub : submissions) {
                if (sub != null && sub.getId() != null) {
                    GradeEntity grade = gradeRepo.getBySubmissionId(sub.getId());
                    if (grade != null && grade.getId() != null) {
                        gradeRepo.deleteGrade(grade.getId());
                    }
                    submissionRepo.deleteSubmission(sub.getId());
                }
            }
        }
        assignmentRepo.deleteAssignment(assignmentId);
    }

    private void verifyTeacherOwnsClassroom(Integer classroomId, Integer teacherId) {
        if (classroomId == null || teacherId == null) {
            throw new IllegalStateException("Access denied.");
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
        if (classroom == null || classroom.getTeacher() == null || !teacherId.equals(classroom.getTeacher().getId())) {
            throw new IllegalStateException("Access denied.");
        }
    }
}
