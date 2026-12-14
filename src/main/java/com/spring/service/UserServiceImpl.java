package com.spring.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.config.PasswordHasher;
import com.spring.config.UrlUtils;
import com.spring.dto.UserDTO;
import com.spring.entity.TeacherInvitationEntity;
import com.spring.entity.UserEntity;
import com.spring.mapper.UserMapper;
import com.spring.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;
    private final TeacherInvitationService teacherInvitationService;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public Integer saveUser(UserDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("User details are required.");
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty() && !PasswordHasher.isHashed(dto.getPassword())) {
            dto.setPassword(PasswordHasher.hash(dto.getPassword()));
        }
        return userRepo.saveUser(UserMapper.toEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDTO> getAllUsers() {
        return UserMapper.toDTOList(userRepo.getAllUsers());
    }

    @Transactional(readOnly = true)
    @Override
    public UserDTO getByUserId(Integer id) {
        if (id == null) {
            return null;
        }
        return UserMapper.toDTO(userRepo.getByUserId(id));
    }

    @Transactional
    @Override
    public Integer updateUser(UserDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new IllegalArgumentException("User ID is required.");
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty() && !PasswordHasher.isHashed(dto.getPassword())) {
            dto.setPassword(PasswordHasher.hash(dto.getPassword()));
        }
        return userRepo.updateUser(UserMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public void deleteUser(Integer id) {
        userRepo.deleteUser(id);
    }

    @Transactional(readOnly = true)
    @Override
    public UserDTO getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return UserMapper.toDTO(userRepo.getByEmail(email));
    }

    @Transactional
    @Override
    public UserDTO login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        UserEntity user = userRepo.getByEmail(email);
        if (user != null && PasswordHasher.matches(password, user.getPassword())) {
            if (!PasswordHasher.isHashed(user.getPassword())) {
                user.setPassword(PasswordHasher.hash(password));
                userRepo.updateUser(user);
            }
            return UserMapper.toDTO(user);
        }
        return null;
    }

    @Transactional
    @Override
    public UserDTO authenticate(String email, String password) {
        UserDTO user = login(email, password);
        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password!");
        }
        if ("PENDING_APPROVAL".equalsIgnoreCase(user.getAccountStatus())) {
            throw new IllegalStateException("Your Teacher account is pending Admin approval.");
        }
        if ("REJECTED".equalsIgnoreCase(user.getAccountStatus())) {
            throw new IllegalStateException("Your Teacher registration request was declined by Admin.");
        }
        user.setPassword(null);
        return user;
    }

    @Transactional
    @Override
    public Integer register(UserDTO dto) {
        if (dto == null || dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (userRepo.getByEmail(dto.getEmail().trim()) != null) {
            throw new IllegalArgumentException("Email already exists: " + dto.getEmail());
        }
        if (dto.getRole() == null || dto.getRole().trim().isEmpty()) {
            dto.setRole("STUDENT");
        }
        if (dto.getAccountStatus() == null || dto.getAccountStatus().trim().isEmpty()) {
            dto.setAccountStatus("ACTIVE");
        }
        if (dto.getEmailNotifications() == null) {
            dto.setEmailNotifications(true);
        }
        if (dto.getCreatedAt() == null) {
            dto.setCreatedAt(LocalDateTime.now());
        }
        dto.setEmail(dto.getEmail().trim());
        dto.setPassword(PasswordHasher.hash(dto.getPassword()));
        return userRepo.saveUser(UserMapper.toEntity(dto));
    }

    @Transactional
    @Override
    public Integer registerWithPolicy(UserDTO dto, String accountType, String teacherAuthMethod, String inviteCode) {
        if (dto == null) {
            throw new IllegalArgumentException("Registration details are required.");
        }
        boolean wantsTeacher = "TEACHER".equalsIgnoreCase(accountType);
        dto.setRole(wantsTeacher ? "TEACHER" : "STUDENT");
        dto.setAccountStatus("ACTIVE");
        return register(dto);
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDTO> getUsersByRole(String role) {
        return UserMapper.toDTOList(userRepo.getUsersByRole(role));
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDTO> getPendingTeachers() {
        return UserMapper.toDTOList(userRepo.getUsersByRoleAndApprovalStatus("TEACHER", "PENDING_APPROVAL"));
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserDTO> getActiveTeachers() {
        List<UserDTO> teachers = getUsersByRole("TEACHER");
        List<UserDTO> active = new ArrayList<>();
        for (UserDTO u : teachers) {
            if (!"PENDING_APPROVAL".equalsIgnoreCase(u.getAccountStatus())
                    && !"REJECTED".equalsIgnoreCase(u.getAccountStatus())) {
                active.add(u);
            }
        }
        return active;
    }

    @Transactional
    @Override
    public UserDTO approveTeacher(Integer id) {
        UserEntity target = userRepo.getByUserId(id);
        if (target == null || !"TEACHER".equalsIgnoreCase(target.getRole())) {
            return null;
        }
        target.setAccountStatus("ACTIVE");
        userRepo.updateUser(target);
        notificationService.notifyUser(
                target.getId(),
                "Teacher Account Approved",
                "Your Teacher account has been approved by the Administrator. You can now create classes.");
        UserDTO dto = UserMapper.toDTO(target);
        if (dto != null) {
            dto.setPassword(null);
        }
        return dto;
    }

    @Transactional
    @Override
    public void rejectTeacher(Integer id) {
        UserEntity target = userRepo.getByUserId(id);
        if (target != null && "TEACHER".equalsIgnoreCase(target.getRole())) {
            target.setAccountStatus("REJECTED");
            userRepo.updateUser(target);
        }
    }

    @Transactional
    @Override
    public UserDTO updateProfile(Integer userId, String name, String email, String bio, String avatarUrl) {
        if (userId == null) {
            throw new IllegalArgumentException("User session not found.");
        }
        UserEntity existing = userRepo.getByUserId(userId);
        if (existing == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full Name cannot be empty.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email address cannot be empty.");
        }
        String trimmedEmail = email.trim();
        UserEntity byEmail = userRepo.getByEmail(trimmedEmail);
        if (byEmail != null && !byEmail.getId().equals(userId)) {
            throw new IllegalArgumentException("This email is already in use by another account.");
        }
        existing.setName(name.trim());
        existing.setEmail(trimmedEmail);
        existing.setBio(bio != null ? bio.trim() : null);
        existing.setAvatarUrl(UrlUtils.normalizeUrl(avatarUrl));
        userRepo.updateUser(existing);

        UserDTO updated = UserMapper.toDTO(existing);
        if (updated != null) {
            updated.setPassword(null);
        }
        return updated;
    }

    @Transactional
    @Override
    public void changePassword(Integer userId, String currentPassword, String newPassword) {
        if (userId == null) {
            throw new IllegalArgumentException("User session not found.");
        }
        UserEntity existing = userRepo.getByUserId(userId);
        if (existing == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        if (currentPassword == null || newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter both your current password and a new password.");
        }
        if (newPassword.trim().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        if (!PasswordHasher.matches(currentPassword, existing.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        existing.setPassword(PasswordHasher.hash(newPassword));
        userRepo.updateUser(existing);
    }

    @Transactional
    @Override
    public UserDTO updateNotificationPreferences(Integer userId, boolean enabled) {
        if (userId == null) {
            throw new IllegalArgumentException("User session not found.");
        }
        UserEntity existing = userRepo.getByUserId(userId);
        if (existing == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        existing.setEmailNotifications(enabled);
        userRepo.updateUser(existing);
        UserDTO updated = UserMapper.toDTO(existing);
        if (updated != null) {
            updated.setPassword(null);
        }
        return updated;
    }
}
