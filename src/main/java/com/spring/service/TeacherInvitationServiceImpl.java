package com.spring.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.entity.TeacherInvitationEntity;
import com.spring.repository.TeacherInvitationRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class TeacherInvitationServiceImpl implements TeacherInvitationService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final TeacherInvitationRepository invitationRepo;

    @Transactional
    @Override
    public TeacherInvitationEntity createInvitation(String invitedEmail, Integer adminId, int validDays) {
        TeacherInvitationEntity entity = new TeacherInvitationEntity();
        entity.setInviteCode(generateCode());
        String cleanEmail = (invitedEmail != null && !invitedEmail.trim().isEmpty()) ? invitedEmail.trim().toLowerCase() : null;
        entity.setInvitedEmail(cleanEmail);
        entity.setCreatedByAdminId(adminId);
        entity.setUsed(false);
        entity.setCreatedAt(LocalDateTime.now());
        if (validDays > 0) {
            entity.setExpiresAt(LocalDateTime.now().plusDays(validDays));
        }
        Integer id = invitationRepo.save(entity);
        entity.setId(id);
        return entity;
    }

    @Transactional(readOnly = true)
    @Override
    public List<TeacherInvitationEntity> getAllInvitations() {
        return invitationRepo.getAll();
    }

    @Transactional(readOnly = true)
    @Override
    public TeacherInvitationEntity validateUsable(String inviteCode, String registrantEmail) {
        if (inviteCode == null || inviteCode.trim().isEmpty()) {
            throw new RuntimeException("Teacher invitation code is required.");
        }
        TeacherInvitationEntity invite = invitationRepo.getByInviteCode(inviteCode);
        if (invite == null) {
            throw new RuntimeException("Invalid teacher invitation code.");
        }
        if (Boolean.TRUE.equals(invite.getUsed())) {
            throw new RuntimeException("This teacher invitation code has already been used.");
        }
        if (invite.getExpiresAt() != null && invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("This teacher invitation code has expired.");
        }
        if (invite.getInvitedEmail() != null && !invite.getInvitedEmail().trim().isEmpty()) {
            if (registrantEmail == null || !invite.getInvitedEmail().equalsIgnoreCase(registrantEmail.trim())) {
                throw new RuntimeException("This invitation code is restricted to " + invite.getInvitedEmail() + ".");
            }
        }
        return invite;
    }

    @Transactional
    @Override
    public void markUsed(Integer invitationId, Integer userId) {
        if (invitationId == null) {
            return;
        }
        TeacherInvitationEntity invite = invitationRepo.getById(invitationId);
        if (invite != null) {
            invite.setUsed(true);
            invite.setUsedByUserId(userId);
            invitationRepo.update(invite);
        }
    }

    @Transactional
    @Override
    public void deleteInvitation(Integer id) {
        invitationRepo.delete(id);
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder("TCH-");
        for (int i = 0; i < 8; i++) {
            if (i == 4) {
                sb.append('-');
            }
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
