package com.spring.mapper;

import java.util.List;
import com.spring.dto.AssignmentDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;

public class AssignmentMapper {

    public static AssignmentEntity toEntity(AssignmentDTO dto) {
        if (dto == null) return null;
        AssignmentEntity entity = new AssignmentEntity();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setPoints(dto.getPoints());
        entity.setAttachmentUrl(dto.getAttachmentUrl());
        entity.setTopic(dto.getTopic());
        entity.setStatus(dto.getStatus());
        entity.setLatePolicy(dto.getLatePolicy());
        entity.setDueDate(dto.getDueDate());
        if (dto.getClassroomId() != null) {
            ClassroomEntity classroom = new ClassroomEntity();
            classroom.setId(dto.getClassroomId());
            if (dto.getClassName() != null) {
                classroom.setClassName(dto.getClassName());
            }
            entity.setClassroom(classroom);
        }
        return entity;
    }

    public static AssignmentDTO toDTO(AssignmentEntity entity) {
        if (entity == null) return null;
        AssignmentDTO dto = new AssignmentDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setPoints(entity.getPoints());
        dto.setAttachmentUrl(entity.getAttachmentUrl());
        dto.setTopic(entity.getTopic());
        dto.setStatus(entity.getStatus());
        dto.setLatePolicy(entity.getLatePolicy());
        dto.setDueDate(entity.getDueDate());
        if (entity.getClassroom() != null) {
            dto.setClassroomId(entity.getClassroom().getId());
            dto.setClassName(entity.getClassroom().getClassName());
            if (entity.getClassroom().getTeacher() != null) {
                dto.setTeacherName(entity.getClassroom().getTeacher().getName());
            }
        }
        return dto;
    }

    public static List<AssignmentDTO> toDTOList(List<AssignmentEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(AssignmentMapper::toDTO).toList();
    }

    public static List<AssignmentEntity> toEntityList(List<AssignmentDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(AssignmentMapper::toEntity).toList();
    }
}
