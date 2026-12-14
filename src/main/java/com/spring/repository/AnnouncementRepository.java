package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.AnnouncementEntity;

public interface AnnouncementRepository {
    Integer saveAnnouncement(AnnouncementEntity entity);
    List<AnnouncementEntity> getAllAnnouncements();
    AnnouncementEntity getByAnnouncementId(Integer id);
    Integer updateAnnouncement(AnnouncementEntity entity);
    void deleteAnnouncement(Integer id);
    List<AnnouncementEntity> getAnnouncementsByClassroomId(Integer classroomId);
    List<AnnouncementEntity> getAnnouncementsByClassroomIds(Collection<Integer> classroomIds);
}
