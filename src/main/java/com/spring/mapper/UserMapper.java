package com.spring.mapper;

import java.util.List;
import com.spring.dto.UserDTO;
import com.spring.entity.UserEntity;

public class UserMapper {

    public static UserEntity toEntity(UserDTO dto) {
        if (dto == null) return null;
        UserEntity entity = new UserEntity();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setPassword(dto.getPassword());
        entity.setRole(dto.getRole());
        entity.setAccountStatus(dto.getAccountStatus());
        entity.setAvatarUrl(dto.getAvatarUrl());
        entity.setBio(dto.getBio());
        entity.setEmailNotifications(dto.getEmailNotifications());
        entity.setCreatedAt(dto.getCreatedAt());
        return entity;
    }

    public static UserDTO toDTO(UserEntity entity) {
        if (entity == null) return null;
        UserDTO dto = new UserDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setPassword(entity.getPassword());
        dto.setRole(entity.getRole());
        dto.setAccountStatus(entity.getAccountStatus());
        dto.setAvatarUrl(entity.getAvatarUrl());
        dto.setBio(entity.getBio());
        dto.setEmailNotifications(entity.getEmailNotifications());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static List<UserDTO> toDTOList(List<UserEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(UserMapper::toDTO).toList();
    }

    public static List<UserEntity> toEntityList(List<UserDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(UserMapper::toEntity).toList();
    }
}
