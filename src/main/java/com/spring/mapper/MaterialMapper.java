package com.spring.mapper;

import java.util.List;
import com.spring.dto.MaterialDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.MaterialEntity;
import com.spring.entity.UserEntity;

public class MaterialMapper {

    public static MaterialEntity toEntity(MaterialDTO dto) {
        if (dto == null) return null;
        MaterialEntity entity = new MaterialEntity();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setFileUrl(dto.getFileUrl());
        entity.setUploadedAt(dto.getUploadedAt());
        if (dto.getClassroomId() != null) {
            ClassroomEntity classroom = new ClassroomEntity();
            classroom.setId(dto.getClassroomId());
            if (dto.getClassName() != null) {
                classroom.setClassName(dto.getClassName());
            }
            entity.setClassroom(classroom);
        }
        if (dto.getTeacherId() != null) {
            UserEntity teacher = new UserEntity();
            teacher.setId(dto.getTeacherId());
            if (dto.getTeacherName() != null) {
                teacher.setName(dto.getTeacherName());
            }
            entity.setTeacher(teacher);
        }
        return entity;
    }

    public static MaterialDTO toDTO(MaterialEntity entity) {
        if (entity == null) return null;
        MaterialDTO dto = new MaterialDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setFileUrl(entity.getFileUrl());
        dto.setUploadedAt(entity.getUploadedAt());
        if (entity.getClassroom() != null) {
            dto.setClassroomId(entity.getClassroom().getId());
            dto.setClassName(entity.getClassroom().getClassName());
        }
        if (entity.getTeacher() != null) {
            dto.setTeacherId(entity.getTeacher().getId());
            dto.setTeacherName(entity.getTeacher().getName());
        }
        return dto;
    }

    public static List<MaterialDTO> toDTOList(List<MaterialEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(MaterialMapper::toDTO).toList();
    }

    public static List<MaterialEntity> toEntityList(List<MaterialDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(MaterialMapper::toEntity).toList();
    }
}
