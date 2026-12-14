package com.spring.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.spring.dto.AnnouncementDTO;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;

public interface AnnouncementService {

    public Integer saveAnnouncement(AnnouncementDTO dto);

    public List<AnnouncementDTO> getAllAnnouncements();

    public AnnouncementDTO getByAnnouncementId(Integer id);

    public Integer updateAnnouncement(AnnouncementDTO dto);

    public void deleteAnnouncement(Integer id);

    public List<AnnouncementDTO> getAnnouncementsByClassroomId(Integer classroomId);

    public List<AnnouncementDTO> getAnnouncementsByClassroomIds(Collection<Integer> classroomIds);

    public List<AnnouncementDTO> getAnnouncementsForUser(UserDTO user, Integer classroomId);

    public Map<Integer, List<CommentDTO>> buildCommentsMap(List<AnnouncementDTO> announcements);

    public Integer createAnnouncementForTeacher(AnnouncementDTO dto, UserDTO teacher);

    public void updateAnnouncementForTeacher(AnnouncementDTO dto, UserDTO teacher);

    public Integer deleteAnnouncementForTeacher(Integer announcementId, UserDTO teacher);
}
