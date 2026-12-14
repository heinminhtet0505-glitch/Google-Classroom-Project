package com.spring.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.mapper.ClassroomMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;

    @Transactional
    @Override
    public Integer saveClassroom(ClassroomDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Classroom details are required.");
        }
        if (dto.getClassCode() == null || dto.getClassCode().trim().isEmpty()) {
            dto.setClassCode(generateClassCode());
        } else {
            dto.setClassCode(dto.getClassCode().trim().toLowerCase());
        }
        if (dto.getIsArchived() == null) {
            dto.setIsArchived(false);
        }
        return classroomRepo.saveClassroom(ClassroomMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomDTO> getAllClassrooms() {
        return ClassroomMapper.toDTOList(classroomRepo.getAllClassrooms());
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomDTO getByClassroomId(Integer id) {
        if (id == null) {
            return null;
        }
        return ClassroomMapper.toDTO(classroomRepo.getByClassroomId(id));
    }

    @Transactional
    @Override
    public Integer updateClassroom(ClassroomDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("Classroom ID is required for update.");
        }
        return classroomRepo.updateClassroom(ClassroomMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteClassroom(Integer id) {
        classroomRepo.deleteClassroom(id);
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomDTO getByClassCode(String classCode) {
        if (classCode == null || classCode.trim().isEmpty()) {
            return null;
        }
        return ClassroomMapper.toDTO(classroomRepo.getByClassCode(classCode));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomDTO> getClassroomsByTeacherId(Integer teacherId) {
        if (teacherId == null) {
            return Collections.emptyList();
        }
        return ClassroomMapper.toDTOList(classroomRepo.getClassroomsByTeacherId(teacherId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomDTO> getClassroomsForUser(UserDTO user) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if ("ADMIN".equals(role)) {
            return getAllClassrooms();
        }
        if ("TEACHER".equals(role)) {
            return getClassroomsByTeacherId(user.getId());
        }
        List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByStudentId(user.getId());
        if (enrollments == null || enrollments.isEmpty()) {
            return Collections.emptyList();
        }
        List<ClassroomDTO> result = new ArrayList<>();
        for (EnrollmentEntity enrollment : enrollments) {
            if (EnrollmentEntity.isApproved(enrollment) && enrollment.getClassroom() != null) {
                ClassroomDTO dto = ClassroomMapper.toDTO(enrollment.getClassroom());
                if (dto != null) {
                    result.add(dto);
                }
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isTeacherOwner(Integer classroomId, Integer teacherId) {
        if (classroomId == null || teacherId == null) {
            return false;
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
        return classroom != null
                && classroom.getTeacher() != null
                && teacherId.equals(classroom.getTeacher().getId());
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasUserAccess(Integer classroomId, UserDTO user) {
        if (classroomId == null || user == null || user.getId() == null) {
            return false;
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
        if (classroom == null) {
            return false;
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if ("ADMIN".equals(role)) {
            return true;
        }
        if ("TEACHER".equals(role)) {
            return classroom.getTeacher() != null && user.getId().equals(classroom.getTeacher().getId());
        }
        return EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, user.getId()));
    }

    @Transactional
    @Override
    public ClassroomDTO updateOwnedClassroom(ClassroomDTO dto, Integer teacherId) {
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("Classroom ID is required.");
        }
        ClassroomEntity existing = classroomRepo.getByClassroomId(dto.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Classroom not found.");
        }
        if (teacherId == null || existing.getTeacher() == null || !teacherId.equals(existing.getTeacher().getId())) {
            throw new IllegalStateException("Access denied.");
        }
        dto.setTeacherId(existing.getTeacher().getId());
        dto.setClassCode(existing.getClassCode());
        if (dto.getIsArchived() == null) {
            dto.setIsArchived(existing.getIsArchived());
        }
        classroomRepo.updateClassroom(ClassroomMapper.toEntity(dto));
        return ClassroomMapper.toDTO(classroomRepo.getByClassroomId(dto.getId()));
    }

    private String generateClassCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toLowerCase();
    }
}
