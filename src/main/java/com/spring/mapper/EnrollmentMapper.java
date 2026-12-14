package com.spring.mapper;

import java.util.List;
import com.spring.dto.EnrollmentDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.UserEntity;

public class EnrollmentMapper {

    public static EnrollmentEntity toEntity(EnrollmentDTO dto) {
        if (dto == null) return null;
        EnrollmentEntity entity = new EnrollmentEntity();
        entity.setId(dto.getId());
        entity.setJoinedAt(dto.getJoinedAt());
        if (dto.getStatus() != null && !dto.getStatus().trim().isEmpty()) {
            entity.setStatus(dto.getStatus().trim().toUpperCase());
        }
        entity.setApprovedAt(dto.getApprovedAt());
        if (dto.getClassroomId() != null) {
            ClassroomEntity classroom = new ClassroomEntity();
            classroom.setId(dto.getClassroomId());
            if (dto.getClassName() != null) {
                classroom.setClassName(dto.getClassName());
            }
            if (dto.getClassCode() != null) {
                classroom.setClassCode(dto.getClassCode());
            }
            entity.setClassroom(classroom);
        }
        if (dto.getStudentId() != null) {
            UserEntity student = new UserEntity();
            student.setId(dto.getStudentId());
            if (dto.getStudentName() != null) {
                student.setName(dto.getStudentName());
            }
            if (dto.getStudentEmail() != null) {
                student.setEmail(dto.getStudentEmail());
            }
            entity.setStudent(student);
        }
        return entity;
    }

    public static EnrollmentDTO toDTO(EnrollmentEntity entity) {
        if (entity == null) return null;
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(entity.getId());
        dto.setJoinedAt(entity.getJoinedAt());
        dto.setStatus(entity.getStatus());
        dto.setApprovedAt(entity.getApprovedAt());
        if (entity.getClassroom() != null) {
            dto.setClassroomId(entity.getClassroom().getId());
            dto.setClassName(entity.getClassroom().getClassName());
            dto.setClassCode(entity.getClassroom().getClassCode());
        }
        if (entity.getStudent() != null) {
            dto.setStudentId(entity.getStudent().getId());
            dto.setStudentName(entity.getStudent().getName());
            dto.setStudentEmail(entity.getStudent().getEmail());
        }
        return dto;
    }

    public static List<EnrollmentDTO> toDTOList(List<EnrollmentEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(EnrollmentMapper::toDTO).toList();
    }

    public static List<EnrollmentEntity> toEntityList(List<EnrollmentDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(EnrollmentMapper::toEntity).toList();
    }
}
