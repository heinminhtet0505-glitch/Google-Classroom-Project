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
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.UserEntity;
import com.spring.mapper.EnrollmentMapper;
import com.spring.mapper.UserMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepo;
    private final ClassroomRepository classroomRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveEnrollment(EnrollmentDTO dto) {
        if (dto == null || dto.getClassroomId() == null || dto.getStudentId() == null) {
            throw new IllegalArgumentException("Classroom and student are required.");
        }
        if (enrollmentRepo.getByClassroomAndStudent(dto.getClassroomId(), dto.getStudentId()) != null) {
            throw new IllegalStateException("Student is already enrolled in this classroom!");
        }
        if (dto.getJoinedAt() == null) {
            dto.setJoinedAt(LocalDateTime.now());
        }
        if (dto.getStatus() == null || dto.getStatus().trim().isEmpty()) {
            dto.setStatus(EnrollmentEntity.STATUS_APPROVED);
        }
        if (EnrollmentEntity.STATUS_APPROVED.equalsIgnoreCase(dto.getStatus()) && dto.getApprovedAt() == null) {
            dto.setApprovedAt(LocalDateTime.now());
        }
        return enrollmentRepo.saveEnrollment(EnrollmentMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getAllEnrollments() {
        return EnrollmentMapper.toDTOList(enrollmentRepo.getAllEnrollments());
    }

    @Transactional(readOnly = true)
    @Override
    public EnrollmentDTO getByEnrollmentId(Integer id) {
        return EnrollmentMapper.toDTO(enrollmentRepo.getByEnrollmentId(id));
    }

    @Transactional
    @Override
    public Integer updateEnrollment(EnrollmentDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("Enrollment ID is required.");
        }
        return enrollmentRepo.updateEnrollment(EnrollmentMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteEnrollment(Integer id) {
        enrollmentRepo.deleteEnrollment(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getEnrollmentsByStudentId(Integer studentId) {
        return filterApprovedDTOs(enrollmentRepo.getEnrollmentsByStudentId(studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getEnrollmentsByClassroomId(Integer classroomId) {
        return filterApprovedDTOs(enrollmentRepo.getEnrollmentsByClassroomId(classroomId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getEnrollmentsByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return filterApprovedDTOs(enrollmentRepo.getEnrollmentsByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getPendingEnrollmentsByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        return EnrollmentMapper.toDTOList(
                enrollmentRepo.getEnrollmentsByClassroomIdAndStatus(classroomId, EnrollmentEntity.STATUS_PENDING));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getPendingEnrollmentsForTeacher(Integer teacherId) {
        if (teacherId == null) {
            return Collections.emptyList();
        }
        List<Integer> ids = getTeacherClassroomIds(teacherId);
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        return EnrollmentMapper.toDTOList(
                enrollmentRepo.getEnrollmentsByClassroomIdsAndStatus(ids, EnrollmentEntity.STATUS_PENDING));
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Integer, Integer> getPendingCountByClassroomForTeacher(Integer teacherId) {
        List<EnrollmentDTO> pending = getPendingEnrollmentsForTeacher(teacherId);
        Map<Integer, Integer> counts = new HashMap<>();
        for (EnrollmentDTO e : pending) {
            if (e != null && e.getClassroomId() != null) {
                counts.put(e.getClassroomId(), counts.getOrDefault(e.getClassroomId(), 0) + 1);
            }
        }
        return counts;
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getStudentJoinRequests(Integer studentId) {
        if (studentId == null) {
            return Collections.emptyList();
        }
        List<EnrollmentDTO> requests = new ArrayList<>();
        List<EnrollmentEntity> pending = enrollmentRepo.getEnrollmentsByStudentIdAndStatus(
                studentId, EnrollmentEntity.STATUS_PENDING);
        if (pending != null) {
            requests.addAll(EnrollmentMapper.toDTOList(pending));
        }
        List<EnrollmentEntity> rejected = enrollmentRepo.getEnrollmentsByStudentIdAndStatus(
                studentId, EnrollmentEntity.STATUS_REJECTED);
        if (rejected != null) {
            requests.addAll(EnrollmentMapper.toDTOList(rejected));
        }
        return requests;
    }

    @Transactional(readOnly = true)
    @Override
    public EnrollmentDTO getByClassroomAndStudent(Integer classroomId, Integer studentId) {
        return EnrollmentMapper.toDTO(enrollmentRepo.getByClassroomAndStudent(classroomId, studentId));
    }

    @Transactional
    @Override
    public Integer joinClass(String classCode, Integer studentId) {
        if (classCode == null || classCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Class code is required!");
        }
        if (studentId == null) {
            throw new IllegalArgumentException("Student ID is required!");
        }

        UserEntity studentUser = userRepo.getByUserId(studentId);
        if (studentUser == null || !"STUDENT".equalsIgnoreCase(studentUser.getRole())) {
            throw new IllegalStateException("Only Student accounts can join a classroom!");
        }
        if ("PENDING_APPROVAL".equalsIgnoreCase(studentUser.getAccountStatus())
                || "REJECTED".equalsIgnoreCase(studentUser.getAccountStatus())) {
            throw new IllegalStateException("Your account is not active.");
        }

        ClassroomEntity classroom = classroomRepo.getByClassCode(classCode.trim());
        if (classroom == null) {
            throw new IllegalArgumentException("No classroom found with class code: " + classCode);
        }

        if (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(studentId)) {
            throw new IllegalStateException("You are the teacher of this classroom. You cannot join your own class!");
        }

        EnrollmentEntity existing = enrollmentRepo.getByClassroomAndStudent(classroom.getId(), studentId);
        if (existing != null) {
            if (EnrollmentEntity.STATUS_PENDING.equalsIgnoreCase(existing.getStatus())) {
                throw new IllegalStateException("Your join request is already pending teacher approval.");
            }
            if (EnrollmentEntity.STATUS_REJECTED.equalsIgnoreCase(existing.getStatus())) {
                throw new IllegalStateException("Your request to join this classroom was declined by the teacher.");
            }
            throw new IllegalStateException("You have already joined this classroom!");
        }

        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setClassroom(classroom);

        UserEntity student = new UserEntity();
        student.setId(studentId);
        enrollment.setStudent(student);

        enrollment.setJoinedAt(LocalDateTime.now());
        enrollment.setStatus(EnrollmentEntity.STATUS_PENDING);
        enrollment.setApprovedAt(null);

        Integer enrollmentId = enrollmentRepo.saveEnrollment(enrollment);
        if (notificationService != null && classroom.getTeacher() != null && classroom.getTeacher().getId() != null) {
            String studentDisplay = studentUser.getName() != null ? studentUser.getName() : "A student";
            notificationService.notifyUser(
                    classroom.getTeacher().getId(),
                    "New Join Request: " + classroom.getClassName(),
                    studentDisplay + " requested to join " + classroom.getClassName() + ". Review in People.");
        }
        return enrollmentId;
    }

    @Transactional
    @Override
    public EnrollmentDTO approveEnrollment(Integer enrollmentId, Integer teacherId) {
        EnrollmentEntity enrollment = requireOwnedEnrollment(enrollmentId, teacherId);
        enrollment.setStatus(EnrollmentEntity.STATUS_APPROVED);
        enrollment.setApprovedAt(LocalDateTime.now());
        if (enrollment.getJoinedAt() == null) {
            enrollment.setJoinedAt(enrollment.getApprovedAt());
        }
        enrollmentRepo.updateEnrollment(enrollment);

        if (notificationService != null && enrollment.getStudent() != null && enrollment.getStudent().getId() != null) {
            String className = enrollment.getClassroom().getClassName() != null
                    ? enrollment.getClassroom().getClassName()
                    : "Classroom";
            notificationService.notifyUser(
                    enrollment.getStudent().getId(),
                    "Join Request Approved",
                    "Your request to join " + className + " has been approved. You can now enter the classroom.");
        }
        return EnrollmentMapper.toDTO(enrollment);
    }

    @Transactional
    @Override
    public EnrollmentDTO rejectEnrollment(Integer enrollmentId, Integer teacherId) {
        EnrollmentEntity enrollment = requireOwnedEnrollment(enrollmentId, teacherId);
        enrollment.setStatus(EnrollmentEntity.STATUS_REJECTED);
        enrollment.setApprovedAt(null);
        enrollmentRepo.updateEnrollment(enrollment);

        if (notificationService != null && enrollment.getStudent() != null && enrollment.getStudent().getId() != null) {
            String className = enrollment.getClassroom().getClassName() != null
                    ? enrollment.getClassroom().getClassName()
                    : "Classroom";
            notificationService.notifyUser(
                    enrollment.getStudent().getId(),
                    "Join Request Declined",
                    "Your request to join " + className + " was declined by the teacher.");
        }
        return EnrollmentMapper.toDTO(enrollment);
    }

    @Transactional
    @Override
    public void cancelJoinRequest(Integer enrollmentId, Integer studentId) {
        if (enrollmentId == null || studentId == null) {
            throw new IllegalArgumentException("Enrollment ID is required.");
        }
        EnrollmentEntity enrollment = enrollmentRepo.getByEnrollmentId(enrollmentId);
        if (enrollment == null) {
            return;
        }
        if (enrollment.getStudent() == null || !studentId.equals(enrollment.getStudent().getId())) {
            throw new SecurityException("Access denied.");
        }
        if (EnrollmentEntity.isApproved(enrollment)) {
            throw new IllegalStateException("Approved enrollments cannot be cancelled as a pending request.");
        }
        enrollmentRepo.deleteEnrollment(enrollmentId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<EnrollmentDTO> getEnrollmentsForUser(UserDTO user, Integer classroomId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if (classroomId != null) {
            ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
            if (classroom == null) {
                throw new IllegalArgumentException("Classroom not found.");
            }
            if ("ADMIN".equals(role)) {
                return getEnrollmentsByClassroomId(classroomId);
            }
            if ("TEACHER".equals(role)) {
                if (classroom.getTeacher() == null || !user.getId().equals(classroom.getTeacher().getId())) {
                    throw new IllegalStateException("Access denied.");
                }
                return getEnrollmentsByClassroomId(classroomId);
            }
            if (!EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, user.getId()))) {
                throw new IllegalStateException("Access denied.");
            }
            return getEnrollmentsByClassroomId(classroomId);
        }

        if ("ADMIN".equals(role)) {
            return getAllEnrollments();
        }
        if ("TEACHER".equals(role)) {
            List<Integer> ids = getTeacherClassroomIds(user.getId());
            if (ids.isEmpty()) {
                return Collections.emptyList();
            }
            return getEnrollmentsByClassroomIds(ids);
        }
        return getEnrollmentsByStudentId(user.getId());
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDTO> getAvailableStudentsForClassroom(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        Set<Integer> excludedIds = new HashSet<>();
        collectStudentIds(enrollmentRepo.getEnrollmentsByClassroomId(classroomId), excludedIds);
        collectStudentIds(
                enrollmentRepo.getEnrollmentsByClassroomIdAndStatus(classroomId, EnrollmentEntity.STATUS_PENDING),
                excludedIds);

        List<UserEntity> students = userRepo.getUsersByRole("STUDENT");
        List<UserDTO> available = new ArrayList<>();
        if (students != null) {
            for (UserEntity u : students) {
                if (u != null && !excludedIds.contains(u.getId())
                        && !"PENDING_APPROVAL".equalsIgnoreCase(u.getAccountStatus())
                        && !"REJECTED".equalsIgnoreCase(u.getAccountStatus())) {
                    UserDTO dto = UserMapper.toDTO(u);
                    if (dto != null) {
                        dto.setPassword(null);
                        available.add(dto);
                    }
                }
            }
        }
        return available;
    }

    @Transactional
    @Override
    public EnrollmentDTO enrollStudentByTeacher(Integer classroomId, Integer studentId, String studentEmail, Integer teacherId) {
        if (classroomId == null || teacherId == null) {
            throw new IllegalArgumentException("Classroom ID is required.");
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found.");
        }
        if (classroom.getTeacher() == null || !teacherId.equals(classroom.getTeacher().getId())) {
            throw new SecurityException("Access denied.");
        }

        UserEntity targetStudent = null;
        if (studentId != null) {
            targetStudent = userRepo.getByUserId(studentId);
        } else if (studentEmail != null && !studentEmail.trim().isEmpty()) {
            targetStudent = userRepo.getByEmail(studentEmail.trim());
        }

        if (targetStudent == null) {
            throw new IllegalArgumentException("No student account found for the selected user.");
        }
        if (!"STUDENT".equalsIgnoreCase(targetStudent.getRole())) {
            throw new IllegalArgumentException("Only Student accounts can be enrolled in a classroom.");
        }
        EnrollmentEntity existing = enrollmentRepo.getByClassroomAndStudent(classroomId, targetStudent.getId());
        if (existing != null) {
            if (EnrollmentEntity.isApproved(existing)) {
                throw new IllegalStateException("Student is already enrolled in this classroom!");
            }
            LocalDateTime now = LocalDateTime.now();
            existing.setStatus(EnrollmentEntity.STATUS_APPROVED);
            existing.setApprovedAt(now);
            if (existing.getJoinedAt() == null) {
                existing.setJoinedAt(now);
            }
            enrollmentRepo.updateEnrollment(existing);
            return EnrollmentMapper.toDTO(existing);
        }

        LocalDateTime now = LocalDateTime.now();
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setClassroomId(classroomId);
        dto.setClassName(classroom.getClassName());
        dto.setClassCode(classroom.getClassCode());
        dto.setStudentId(targetStudent.getId());
        dto.setStudentName(targetStudent.getName());
        dto.setStudentEmail(targetStudent.getEmail());
        dto.setJoinedAt(now);
        dto.setStatus(EnrollmentEntity.STATUS_APPROVED);
        dto.setApprovedAt(now);
        Integer id = enrollmentRepo.saveEnrollment(EnrollmentMapper.toEntity(dto));
        dto.setId(id);
        return dto;
    }

    @Transactional
    @Override
    public Integer removeEnrollmentAuthorized(Integer enrollmentId, UserDTO currentUser) {
        if (enrollmentId == null || currentUser == null || currentUser.getId() == null) {
            throw new IllegalArgumentException("Enrollment ID is required.");
        }
        EnrollmentEntity enrollment = enrollmentRepo.getByEnrollmentId(enrollmentId);
        if (enrollment == null || enrollment.getClassroom() == null) {
            return null;
        }
        Integer classroomId = enrollment.getClassroom().getId();
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        boolean isOwner = enrollment.getClassroom().getTeacher() != null
                && currentUser.getId().equals(enrollment.getClassroom().getTeacher().getId());
        boolean isSelf = enrollment.getStudent() != null
                && currentUser.getId().equals(enrollment.getStudent().getId());
        if (!isAdmin && !isOwner && !isSelf) {
            throw new IllegalStateException("Access denied.");
        }
        enrollmentRepo.deleteEnrollment(enrollmentId);
        return classroomId;
    }

    private EnrollmentEntity requireOwnedEnrollment(Integer enrollmentId, Integer teacherId) {
        if (enrollmentId == null || teacherId == null) {
            throw new IllegalArgumentException("Enrollment ID is required.");
        }
        EnrollmentEntity enrollment = enrollmentRepo.getByEnrollmentId(enrollmentId);
        if (enrollment == null || enrollment.getClassroom() == null) {
            throw new IllegalArgumentException("Enrollment request not found.");
        }
        ClassroomEntity classroom = enrollment.getClassroom();
        if (classroom.getTeacher() == null || !teacherId.equals(classroom.getTeacher().getId())) {
            throw new SecurityException("Access denied.");
        }
        return enrollment;
    }

    private List<Integer> getTeacherClassroomIds(Integer teacherId) {
        List<ClassroomEntity> owned = classroomRepo.getClassroomsByTeacherId(teacherId);
        if (owned == null || owned.isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> ids = new ArrayList<>();
        for (ClassroomEntity c : owned) {
            if (c != null && c.getId() != null) {
                ids.add(c.getId());
            }
        }
        return ids;
    }

    private List<EnrollmentDTO> filterApprovedDTOs(List<EnrollmentEntity> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        List<EnrollmentEntity> approved = new ArrayList<>();
        for (EnrollmentEntity e : list) {
            if (EnrollmentEntity.isApproved(e)) {
                approved.add(e);
            }
        }
        return EnrollmentMapper.toDTOList(approved);
    }

    private void collectStudentIds(List<EnrollmentEntity> list, Set<Integer> target) {
        if (list == null) {
            return;
        }
        for (EnrollmentEntity e : list) {
            if (e != null && e.getStudent() != null && e.getStudent().getId() != null) {
                target.add(e.getStudent().getId());
            }
        }
    }
}
