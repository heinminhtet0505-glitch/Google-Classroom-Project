package com.spring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.config.UrlUtils;
import com.spring.dto.AnnouncementDTO;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AnnouncementEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.mapper.AnnouncementMapper;
import com.spring.mapper.CommentMapper;
import com.spring.repository.AnnouncementRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.CommentRepository;
import com.spring.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepo;
    private final ClassroomRepository classroomRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final CommentRepository commentRepo;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveAnnouncement(AnnouncementDTO dto) {
        return announcementRepo.saveAnnouncement(AnnouncementMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AnnouncementDTO> getAllAnnouncements() {
        return AnnouncementMapper.toDTOList(announcementRepo.getAllAnnouncements());
    }

    @Transactional(readOnly = true)
    @Override
    public AnnouncementDTO getByAnnouncementId(Integer id) {
        return AnnouncementMapper.toDTO(announcementRepo.getByAnnouncementId(id));
    }

    @Transactional
    @Override
    public Integer updateAnnouncement(AnnouncementDTO dto) {
        return announcementRepo.updateAnnouncement(AnnouncementMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteAnnouncement(Integer id) {
        announcementRepo.deleteAnnouncement(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<AnnouncementDTO> getAnnouncementsByClassroomId(Integer classroomId) {
        return AnnouncementMapper.toDTOList(announcementRepo.getAnnouncementsByClassroomId(classroomId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AnnouncementDTO> getAnnouncementsByClassroomIds(Collection<Integer> classroomIds) {
        return AnnouncementMapper.toDTOList(announcementRepo.getAnnouncementsByClassroomIds(classroomIds));
    }

    @Transactional(readOnly = true)
    @Override
    public List<AnnouncementDTO> getAnnouncementsForUser(UserDTO user, Integer classroomId) {
        if (user == null || user.getId() == null) {
            return Collections.emptyList();
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
        if (classroomId != null) {
            ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
            if (classroom == null) {
                throw new IllegalArgumentException("Classroom not found.");
            }
            boolean allowed = "ADMIN".equals(role)
                    || ("TEACHER".equals(role) && classroom.getTeacher() != null && user.getId().equals(classroom.getTeacher().getId()))
                    || EnrollmentEntity.isApproved(enrollmentRepo.getByClassroomAndStudent(classroomId, user.getId()));
            if (!allowed) {
                throw new IllegalStateException("Access denied.");
            }
            return getAnnouncementsByClassroomId(classroomId);
        }

        if ("ADMIN".equals(role)) {
            return getAllAnnouncements();
        }
        List<Integer> allowedIds = new ArrayList<>();
        if ("TEACHER".equals(role)) {
            List<ClassroomEntity> classes = classroomRepo.getClassroomsByTeacherId(user.getId());
            if (classes != null) {
                for (ClassroomEntity c : classes) {
                    if (c != null && c.getId() != null) {
                        allowedIds.add(c.getId());
                    }
                }
            }
        } else {
            List<EnrollmentEntity> enrollments = enrollmentRepo.getEnrollmentsByStudentId(user.getId());
            if (enrollments != null) {
                for (EnrollmentEntity e : enrollments) {
                    if (EnrollmentEntity.isApproved(e) && e.getClassroom() != null && e.getClassroom().getId() != null) {
                        allowedIds.add(e.getClassroom().getId());
                    }
                }
            }
        }
        return getAnnouncementsByClassroomIds(allowedIds);
    }

    @Transactional(readOnly = true)
    @Override
    public Map<Integer, List<CommentDTO>> buildCommentsMap(List<AnnouncementDTO> announcements) {
        Map<Integer, List<CommentDTO>> commentsMap = new HashMap<>();
        if (announcements == null) {
            return commentsMap;
        }
        for (AnnouncementDTO a : announcements) {
            if (a != null && a.getId() != null) {
                commentsMap.put(a.getId(), CommentMapper.toDTOList(commentRepo.getCommentsByAnnouncementId(a.getId())));
            }
        }
        return commentsMap;
    }

    @Transactional
    @Override
    public Integer createAnnouncementForTeacher(AnnouncementDTO dto, UserDTO teacher) {
        if (dto == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Announcement details are required.");
        }
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());
        if (dto.getAttachmentUrl() != null) {
            dto.setAttachmentUrl(UrlUtils.normalizeUrl(dto.getAttachmentUrl()));
        }
        dto.setTeacherId(teacher.getId());
        dto.setTeacherName(teacher.getName());
        if (dto.getCreatedAt() == null) {
            dto.setCreatedAt(LocalDateTime.now());
        }
        Integer id = announcementRepo.saveAnnouncement(AnnouncementMapper.toEntity(dto));
        String title = "New Announcement: " + (dto.getTitle() != null ? dto.getTitle() : "Class Update");
        String body = dto.getContent() != null && dto.getContent().length() > 80
                ? dto.getContent().substring(0, 80) + "..."
                : dto.getContent();
        notificationService.notifyClassroomStudents(dto.getClassroomId(), title, body);
        return id;
    }

    @Transactional
    @Override
    public void updateAnnouncementForTeacher(AnnouncementDTO dto, UserDTO teacher) {
        if (dto == null || dto.getId() == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Announcement ID is required.");
        }
        AnnouncementEntity existing = announcementRepo.getByAnnouncementId(dto.getId());
        if (existing == null || existing.getClassroom() == null) {
            throw new IllegalStateException("Access denied.");
        }
        verifyTeacherOwnsClassroom(existing.getClassroom().getId(), teacher.getId());
        verifyTeacherOwnsClassroom(dto.getClassroomId(), teacher.getId());

        if (dto.getAttachmentUrl() != null) {
            dto.setAttachmentUrl(UrlUtils.normalizeUrl(dto.getAttachmentUrl()));
        } else {
            dto.setAttachmentUrl(existing.getAttachmentUrl());
        }
        dto.setTeacherId(teacher.getId());
        dto.setCreatedAt(existing.getCreatedAt() != null ? existing.getCreatedAt() : LocalDateTime.now());
        announcementRepo.updateAnnouncement(AnnouncementMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public Integer deleteAnnouncementForTeacher(Integer announcementId, UserDTO teacher) {
        if (announcementId == null || teacher == null || teacher.getId() == null) {
            throw new IllegalArgumentException("Announcement ID is required.");
        }
        AnnouncementEntity existing = announcementRepo.getByAnnouncementId(announcementId);
        if (existing == null || existing.getClassroom() == null) {
            throw new IllegalStateException("Access denied.");
        }
        Integer classroomId = existing.getClassroom().getId();
        verifyTeacherOwnsClassroom(classroomId, teacher.getId());
        announcementRepo.deleteAnnouncement(announcementId);
        return classroomId;
    }

    private void verifyTeacherOwnsClassroom(Integer classroomId, Integer teacherId) {
        if (classroomId == null || teacherId == null) {
            throw new IllegalStateException("Access denied.");
        }
        ClassroomEntity classroom = classroomRepo.getByClassroomId(classroomId);
        if (classroom == null || classroom.getTeacher() == null || !teacherId.equals(classroom.getTeacher().getId())) {
            throw new IllegalStateException("Access denied.");
        }
    }
}
