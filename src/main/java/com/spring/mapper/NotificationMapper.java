package com.spring.mapper;

import java.util.List;
import com.spring.dto.NotificationDTO;
import com.spring.entity.NotificationEntity;
import com.spring.entity.UserEntity;

public class NotificationMapper {

    public static NotificationEntity toEntity(NotificationDTO dto) {
        if (dto == null) return null;
        NotificationEntity entity = new NotificationEntity();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setMessage(dto.getMessage());
        entity.setIsRead(dto.getIsRead());
        entity.setCreatedAt(dto.getCreatedAt());
        if (dto.getUserId() != null) {
            UserEntity user = new UserEntity();
            user.setId(dto.getUserId());
            entity.setUser(user);
        }
        return entity;
    }

    public static NotificationDTO toDTO(NotificationEntity entity) {
        if (entity == null) return null;
        NotificationDTO dto = new NotificationDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setMessage(entity.getMessage());
        dto.setIsRead(entity.getIsRead());
        dto.setCreatedAt(entity.getCreatedAt());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
        }
        return dto;
    }

    public static List<NotificationDTO> toDTOList(List<NotificationEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(NotificationMapper::toDTO).toList();
    }

    public static List<NotificationEntity> toEntityList(List<NotificationDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(NotificationMapper::toEntity).toList();
    }
}
