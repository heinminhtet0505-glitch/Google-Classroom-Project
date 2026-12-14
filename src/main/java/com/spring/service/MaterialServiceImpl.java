package com.spring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.config.UrlUtils;
import com.spring.dto.MaterialDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.MaterialEntity;
import com.spring.mapper.MaterialMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepository materialRepo;
    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;

    @Transactional
    @Override
    public Integer saveMaterial(MaterialDTO dto) {
        return materialRepo.saveMaterial(MaterialMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<MaterialDTO> getAllMaterials() {
        return MaterialMapper.toDTOList(materialRepo.getAllMaterials());
    }

    @Transactional(readOnly = true)
    @Override
    public MaterialDTO getByMaterialId(Integer id) {
        return MaterialMapper.toDTO(materialRepo.getByMaterialId(id));
    }

    @Transactional
    @Override
    public Integer updateMaterial(MaterialDTO dto) {
        return materialRepo.updateMaterial(MaterialMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteMaterial(Integer id) {
        materialRepo.deleteMaterial(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<MaterialDTO> getMaterialsByClassroomId(Integer classroomId) {
        return MaterialMapper.toDTOList(materialRepo.getMaterialsByClassroomId(classroomId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<MaterialDTO> getMaterialsByClassroomIds(Collection<Integer> classroomIds) {
        return MaterialMapper.toDTOList(materialRepo.getMaterialsByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<MaterialDTO> getMaterialsForUser(UserDTO user, Integer classroomId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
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
            return getMaterialsByClassroomId(classroomId);
        }

        if ("ADMIN".equals(role)) {
            return getAllMaterials();
        }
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
        return getMaterialsByClassroomIds(allowedIds);
    }

    @Transactional
    @Override
    public Integer createMaterialForTeacher(MaterialDTO dto, UserDTO teacher) {
        if (dto == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Material details are required.");
        }
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());
        String normalizedUrl = UrlUtils.normalizeUrl(dto.getFileUrl());
        if (normalizedUrl == null || normalizedUrl.isEmpty()) {
            throw new IllegalArgumentException("Please upload a file or provide a resource URL.");
        }
        dto.setFileUrl(normalizedUrl);
        dto.setTeacherId(teacher.getId());
        dto.setTeacherName(teacher.getName());
        if (dto.getUploadedAt() == null) {
            dto.setUploadedAt(LocalDateTime.now());
        }
        return materialRepo.saveMaterial(MaterialMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void updateMaterialForTeacher(MaterialDTO dto, UserDTO teacher) {
        if (dto == null || dto.getId() == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Material ID is required.");
        }
        MaterialEntity existing = materialRepo.getByMaterialId(dto.getId());
        if (existing == null) {
            throw new IllegalStateException("Access denied.");
        }
        verifyTeacherOwnsClassroom(existing.getClassroom() != null ? existing.getClassroom().getId() : null, teacher.getId());
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());

        String normalizedUrl = UrlUtils.normalizeUrl(dto.getFileUrl());
        if (normalizedUrl != null) {
            dto.setFileUrl(normalizedUrl);
        } else {
            dto.setFileUrl(existing.getFileUrl());
        }
        if (dto.getFileUrl() == null || dto.getFileUrl().trim().isEmpty()) {
            throw new IllegalArgumentException("Please upload a file or provide a resource URL.");
        }
        dto.setTeacherId(teacher.getId());
        dto.setUploadedAt(existing.getUploadedAt() != null ? existing.getUploadedAt() : LocalDateTime.now());
        materialRepo.updateMaterial(MaterialMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public Integer deleteMaterialForTeacher(Integer materialId, UserDTO teacher) {
        if (materialId == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Material ID is required.");
        }
        MaterialEntity existing = materialRepo.getByMaterialId(materialId);
        if (existing == null || existing.getClassroom() == null) {
            throw new IllegalStateException("Access denied.");
        }
        Integer classroomId = existing.getClassroom().getId();
        verifyTeacherOwnsClassroom(classroomId, teacher.getId());
        materialRepo.deleteMaterial(materialId);
        return classroomId;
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
