package com.spring.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "teacher_invitations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherInvitationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invitation_id")
    private Integer id;

    @Column(name = "invite_code", length = 64, nullable = false, unique = true)
    private String inviteCode;

    @Column(name = "invited_email", length = 120)
    private String invitedEmail;

    @Column(name = "created_by_admin_id")
    private Integer createdByAdminId;

    @Column(name = "used", nullable = false)
    private Boolean used;

    @Column(name = "used_by_user_id")
    private Integer usedByUserId;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
