package com.spring.mapper;

import java.util.List;
import com.spring.dto.CommentDTO;
import com.spring.entity.AnnouncementEntity;
import com.spring.entity.CommentEntity;
import com.spring.entity.UserEntity;

public class CommentMapper {

    public static CommentEntity toEntity(CommentDTO dto) {
        if (dto == null) return null;
        CommentEntity entity = new CommentEntity();
        entity.setId(dto.getId());
        entity.setCommentText(dto.getCommentText());
        entity.setCreatedAt(dto.getCreatedAt());
        if (dto.getAnnouncementId() != null) {
            AnnouncementEntity announcement = new AnnouncementEntity();
            announcement.setId(dto.getAnnouncementId());
            entity.setAnnouncement(announcement);
        }
        if (dto.getUserId() != null) {
            UserEntity user = new UserEntity();
            user.setId(dto.getUserId());
            if (dto.getUserName() != null) {
                user.setName(dto.getUserName());
            }
            if (dto.getUserAvatarUrl() != null) {
                user.setAvatarUrl(dto.getUserAvatarUrl());
            }
            entity.setUser(user);
        }
        return entity;
    }

    public static CommentDTO toDTO(CommentEntity entity) {
        if (entity == null) return null;
        CommentDTO dto = new CommentDTO();
        dto.setId(entity.getId());
        dto.setCommentText(entity.getCommentText());
        dto.setCreatedAt(entity.getCreatedAt());
        if (entity.getAnnouncement() != null) {
            dto.setAnnouncementId(entity.getAnnouncement().getId());
        }
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            dto.setUserName(entity.getUser().getName());
            dto.setUserAvatarUrl(entity.getUser().getAvatarUrl());
        }
        return dto;
    }

    public static List<CommentDTO> toDTOList(List<CommentEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(CommentMapper::toDTO).toList();
    }

    public static List<CommentEntity> toEntityList(List<CommentDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(CommentMapper::toEntity).toList();
    }
}
