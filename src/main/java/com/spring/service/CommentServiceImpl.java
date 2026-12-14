package com.spring.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AnnouncementEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.CommentEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.mapper.CommentMapper;
import com.spring.repository.AnnouncementRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.CommentRepository;
import com.spring.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepo;
    private final AnnouncementRepository announcementRepo;
    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;

    @Transactional
    @Override
    public Integer saveComment(CommentDTO dto) {
        return commentRepo.saveComment(CommentMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<CommentDTO> getAllComments() {
        return CommentMapper.toDTOList(commentRepo.getAllComments());
    }

    @Transactional(readOnly = true)
    @Override
    public CommentDTO getByCommentId(Integer id) {
        return CommentMapper.toDTO(commentRepo.getByCommentId(id));
    }

    @Transactional
    @Override
    public Integer updateComment(CommentDTO dto) {
        return commentRepo.updateComment(CommentMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteComment(Integer id) {
        commentRepo.deleteComment(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CommentDTO> getCommentsByAnnouncementId(Integer announcementId) {
        return CommentMapper.toDTOList(commentRepo.getCommentsByAnnouncementId(announcementId));
    }

    @Transactional
    @Override
    public Integer addComment(Integer announcementId, String content, UserDTO user) {
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("Session expired.");
        }
        if (announcementId == null) {
            throw new IllegalArgumentException("Announcement ID is required.");
        }
        AnnouncementEntity announcement = announcementRepo.getByAnnouncementId(announcementId);
        if (announcement == null || announcement.getClassroom() == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }
        Integer classroomId = announcement.getClassroom().getId();
        if (!hasClassroomAccess(classroomId, user)) {
            throw new IllegalStateException("Access denied.");
        }
        if (content != null && !content.trim().isEmpty()) {
            CommentDTO dto = new CommentDTO();
            dto.setAnnouncementId(announcementId);
            dto.setUserId(user.getId());
            dto.setUserName(user.getName());
            dto.setCommentText(content.trim());
            dto.setCreatedAt(LocalDateTime.now());
            commentRepo.saveComment(CommentMapper.toEntity(dto));
        }
        return classroomId;
    }

    @Transactional
    @Override
    public Integer deleteCommentAuthorized(Integer commentId, UserDTO user) {
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("Session expired.");
        }
        if (commentId == null) {
            return null;
        }
        CommentEntity comment = commentRepo.getByCommentId(commentId);
        if (comment == null) {
            return null;
        }
        Integer classroomId = null;
        boolean isClassTeacher = false;
        if (comment.getAnnouncement() != null && comment.getAnnouncement().getClassroom() != null) {
            classroomId = comment.getAnnouncement().getClassroom().getId();
            ClassroomEntity c = classroomRepo.getByClassroomId(classroomId);
            isClassTeacher = c != null && c.getTeacher() != null && user.getId().equals(c.getTeacher().getId());
        }
        boolean isAuthor = comment.getUser() != null && user.getId().equals(comment.getUser().getId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        if (!isAuthor && !isClassTeacher && !isAdmin) {
            throw new IllegalStateException("Access denied.");
        }
        commentRepo.deleteComment(commentId);
        return classroomId;
    }

    private boolean hasClassroomAccess(Integer classroomId, UserDTO user) {
        if (classroomId == null || user == null || user.getId() == null) {
            return false;
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if ("ADMIN".equals(role)) {
            return true;
        }
        ClassroomEntity c = classroomRepo.getByClassroomId(classroomId);
        if (c == null) {
            return false;
        }
        if ("TEACHER".equals(role)) {
            return c.getTeacher() != null && user.getId().equals(c.getTeacher().getId());
        }
        return EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, user.getId()));
    }
}
