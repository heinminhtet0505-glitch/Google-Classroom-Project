package com.spring.repository;

import java.util.List;
import com.spring.entity.TeacherInvitationEntity;

public interface TeacherInvitationRepository {
    Integer save(TeacherInvitationEntity entity);
    TeacherInvitationEntity getById(Integer id);
    TeacherInvitationEntity getByInviteCode(String inviteCode);
    List<TeacherInvitationEntity> getAll();
    void update(TeacherInvitationEntity entity);
    void delete(Integer id);
}
