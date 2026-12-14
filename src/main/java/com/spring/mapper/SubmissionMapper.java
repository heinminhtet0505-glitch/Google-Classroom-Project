package com.spring.mapper;

import java.util.List;
import com.spring.dto.SubmissionDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.entity.UserEntity;

public class SubmissionMapper {

    public static SubmissionEntity toEntity(SubmissionDTO dto) {
        if (dto == null) return null;
        SubmissionEntity entity = new SubmissionEntity();
        entity.setId(dto.getId());
        entity.setFileUrl(dto.getFileUrl());
        entity.setNotes(dto.getNotes());
        entity.setStatus(dto.getStatus());
        entity.setSubmittedAt(dto.getSubmittedAt());
        if (dto.getAssignmentId() != null) {
            AssignmentEntity assignment = new AssignmentEntity();
            assignment.setId(dto.getAssignmentId());
            if (dto.getAssignmentTitle() != null) {
                assignment.setTitle(dto.getAssignmentTitle());
            }
            entity.setAssignment(assignment);
        }
        if (dto.getStudentId() != null) {
            UserEntity student = new UserEntity();
            student.setId(dto.getStudentId());
            if (dto.getStudentName() != null) {
                student.setName(dto.getStudentName());
            }
            entity.setStudent(student);
        }
        return entity;
    }

    public static SubmissionDTO toDTO(SubmissionEntity entity) {
        if (entity == null) return null;
        SubmissionDTO dto = new SubmissionDTO();
        dto.setId(entity.getId());
        dto.setFileUrl(entity.getFileUrl());
        dto.setNotes(entity.getNotes());
        dto.setStatus(entity.getStatus());
        dto.setSubmittedAt(entity.getSubmittedAt());
        if (entity.getAssignment() != null) {
            dto.setAssignmentId(entity.getAssignment().getId());
            dto.setAssignmentTitle(entity.getAssignment().getTitle());
            dto.setPoints(entity.getAssignment().getPoints());
            dto.setDueDate(entity.getAssignment().getDueDate());
            if (entity.getAssignment().getClassroom() != null) {
                dto.setClassroomId(entity.getAssignment().getClassroom().getId());
                dto.setClassName(entity.getAssignment().getClassroom().getClassName());
                if (entity.getAssignment().getClassroom().getTeacher() != null) {
                    dto.setTeacherName(entity.getAssignment().getClassroom().getTeacher().getName());
                }
            }
        }
        if (entity.getStudent() != null) {
            dto.setStudentId(entity.getStudent().getId());
            dto.setStudentName(entity.getStudent().getName());
        }
        return dto;
    }

    public static List<SubmissionDTO> toDTOList(List<SubmissionEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(SubmissionMapper::toDTO).toList();
    }

    public static List<SubmissionEntity> toEntityList(List<SubmissionDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(SubmissionMapper::toEntity).toList();
    }
}
