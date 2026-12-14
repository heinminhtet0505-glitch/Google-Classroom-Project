package com.spring.service;

import java.util.List;
import com.spring.dto.UserDTO;

public interface UserService {

    public Integer saveUser(UserDTO dto);

    public List<UserDTO> getAllUsers();

    public UserDTO getByUserId(Integer id);

    public Integer updateUser(UserDTO dto);

    public void deleteUser(Integer id);

    public UserDTO getByEmail(String email);

    public UserDTO login(String email, String password);

    public UserDTO authenticate(String email, String password);

    public Integer register(UserDTO dto);

    public Integer registerWithPolicy(UserDTO dto, String accountType, String teacherAuthMethod, String inviteCode);

    public List<UserDTO> getUsersByRole(String role);

    public List<UserDTO> getPendingTeachers();

    public List<UserDTO> getActiveTeachers();

    public UserDTO approveTeacher(Integer id);

    public void rejectTeacher(Integer id);

    public UserDTO updateProfile(Integer userId, String name, String email, String bio, String avatarUrl);

    public void changePassword(Integer userId, String currentPassword, String newPassword);

    public UserDTO updateNotificationPreferences(Integer userId, boolean enabled);
}
