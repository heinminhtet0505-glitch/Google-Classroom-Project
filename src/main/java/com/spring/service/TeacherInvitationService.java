package com.spring.service;

import java.util.List;
import com.spring.entity.TeacherInvitationEntity;

public interface TeacherInvitationService {
    TeacherInvitationEntity createInvitation(String invitedEmail, Integer adminId, int validDays);
    List<TeacherInvitationEntity> getAllInvitations();
    TeacherInvitationEntity validateUsable(String inviteCode, String registrantEmail);
    void markUsed(Integer invitationId, Integer userId);
    void deleteInvitation(Integer id);
}
