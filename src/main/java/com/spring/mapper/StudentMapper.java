package com.spring.mapper;

import java.util.List;
import java.util.stream.Collectors;
import com.spring.dto.StudentDTO;
import com.spring.entity.StudentEntity;

public class StudentMapper {

    public static StudentEntity toStudentEntity(StudentDTO dto) {
        if (dto == null) return null;
        StudentEntity entity = new StudentEntity();
        entity.setId(dto.getId());
        entity.setAge(dto.getAge());
        entity.setName(dto.getName());
        return entity;
    }

    public static StudentDTO toStudentDTO(StudentEntity entity) {
        if (entity == null) return null;
        StudentDTO dto = new StudentDTO();
        dto.setId(entity.getId());
        dto.setAge(entity.getAge());
        dto.setName(entity.getName());
        return dto;
    }

    public static List<StudentDTO> toStudentDTOList(List<StudentEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(StudentMapper::toStudentDTO).toList();
    }

    public static List<StudentEntity> toStudentEntityList(List<StudentDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(StudentMapper::toStudentEntity).toList();
    }
}
