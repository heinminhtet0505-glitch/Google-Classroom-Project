package com.spring.mapper;

import java.util.List;
import com.spring.dto.AnnouncementDTO;
import com.spring.entity.AnnouncementEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.UserEntity;

public class AnnouncementMapper {

    public static AnnouncementEntity toEntity(AnnouncementDTO dto) {
        if (dto == null) return null;
        AnnouncementEntity entity = new AnnouncementEntity();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setContent(dto.getContent());
        entity.setAttachmentUrl(dto.getAttachmentUrl());
        entity.setCreatedAt(dto.getCreatedAt());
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
            if (dto.getTeacherAvatarUrl() != null) {
                teacher.setAvatarUrl(dto.getTeacherAvatarUrl());
            }
            entity.setTeacher(teacher);
        }
        return entity;
    }

    public static AnnouncementDTO toDTO(AnnouncementEntity entity) {
        if (entity == null) return null;
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setAttachmentUrl(entity.getAttachmentUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        if (entity.getClassroom() != null) {
            dto.setClassroomId(entity.getClassroom().getId());
            dto.setClassName(entity.getClassroom().getClassName());
        }
        if (entity.getTeacher() != null) {
            dto.setTeacherId(entity.getTeacher().getId());
            dto.setTeacherName(entity.getTeacher().getName());
            dto.setTeacherAvatarUrl(entity.getTeacher().getAvatarUrl());
        }
        return dto;
    }

    public static List<AnnouncementDTO> toDTOList(List<AnnouncementEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(AnnouncementMapper::toDTO).toList();
    }

    public static List<AnnouncementEntity> toEntityList(List<AnnouncementDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(AnnouncementMapper::toEntity).toList();
    }
}
