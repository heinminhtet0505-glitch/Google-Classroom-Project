package com.spring.mapper;

import java.util.List;
import com.spring.dto.GradeDTO;
import com.spring.entity.GradeEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.entity.UserEntity;

public class GradeMapper {

    public static GradeEntity toEntity(GradeDTO dto) {
        if (dto == null) return null;
        GradeEntity entity = new GradeEntity();
        entity.setId(dto.getId());
        entity.setScore(dto.getScore());
        entity.setFeedback(dto.getFeedback());
        entity.setGradedAt(dto.getGradedAt());
        if (dto.getSubmissionId() != null) {
            SubmissionEntity submission = new SubmissionEntity();
            submission.setId(dto.getSubmissionId());
            entity.setSubmission(submission);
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

    public static GradeDTO toDTO(GradeEntity entity) {
        if (entity == null) return null;
        GradeDTO dto = new GradeDTO();
        dto.setId(entity.getId());
        dto.setScore(entity.getScore());
        dto.setFeedback(entity.getFeedback());
        dto.setGradedAt(entity.getGradedAt());
        if (entity.getSubmission() != null) {
            dto.setSubmissionId(entity.getSubmission().getId());
            dto.setFileUrl(entity.getSubmission().getFileUrl());
            if (entity.getSubmission().getStudent() != null) {
                dto.setStudentId(entity.getSubmission().getStudent().getId());
                dto.setStudentName(entity.getSubmission().getStudent().getName());
            }
            if (entity.getSubmission().getAssignment() != null) {
                dto.setAssignmentId(entity.getSubmission().getAssignment().getId());
                dto.setAssignmentTitle(entity.getSubmission().getAssignment().getTitle());
                dto.setMaxPoints(entity.getSubmission().getAssignment().getPoints());
                if (entity.getSubmission().getAssignment().getClassroom() != null) {
                    dto.setClassroomId(entity.getSubmission().getAssignment().getClassroom().getId());
                    dto.setClassName(entity.getSubmission().getAssignment().getClassroom().getClassName());
                }
            }
        }
        if (entity.getTeacher() != null) {
            dto.setTeacherId(entity.getTeacher().getId());
            dto.setTeacherName(entity.getTeacher().getName());
        }
        return dto;
    }

    public static List<GradeDTO> toDTOList(List<GradeEntity> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(GradeMapper::toDTO).toList();
    }

    public static List<GradeEntity> toEntityList(List<GradeDTO> list) {
        if (list == null) return java.util.Collections.emptyList();
        return list.stream().map(GradeMapper::toEntity).toList();
    }
}
