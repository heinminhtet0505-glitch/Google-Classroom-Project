package com.spring.mapper;

import java.util.List;
import com.spring.dto.ClassroomDTO;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.UserEntity;

public class ClassroomMapper {

    public static ClassroomEntity toEntity(ClassroomDTO dto) {
        if (dto == null) return null;
        ClassroomEntity entity = new ClassroomEntity();
        entity.setId(dto.getId());
        entity.setClassCode(dto.getClassCode());
        entity.setClassName(dto.getClassName());
        entity.setSubject(dto.getSubject());
        entity.setSection(dto.getSection());
        entity.setRoom(dto.getRoom());
        entity.setDescription(dto.getDescription());
        entity.setThemeColor(dto.getThemeColor());
        entity.setIsArchived(dto.getIsArchived());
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

    public static ClassroomDTO toDTO(ClassroomEntity entity) {
        if (entity == null) return null;
        ClassroomDTO dto = new ClassroomDTO();
        dto.setId(entity.getId());
        dto.setClassCode(entity.getClassCode());
        dto.setClassName(entity.getClassName());
        dto.setSubject(entity.getSubject());
        dto.setSection(entity.getSection());
        dto.setRoom(entity.getRoom());
        dto.setDescription(entity.getDescription());
        dto.setThemeColor(entity.getThemeColor());
        dto.setIsArchived(entity.getIsArchived());
        if (entity.getTeacher() != null) {
            dto.setTeacherId(entity.getTeacher().getId());
            dto.setTeacherName(entity.getTeacher().getName());
        }
        return dto;
    }

    public static List<ClassroomDTO> toDTOList(List<ClassroomEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(ClassroomMapper::toDTO).toList();
    }

    public static List<ClassroomEntity> toEntityList(List<ClassroomDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(ClassroomMapper::toEntity).toList();
    }
}
