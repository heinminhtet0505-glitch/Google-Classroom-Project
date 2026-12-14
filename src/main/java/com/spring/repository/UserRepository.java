package com.spring.repository;

import java.util.List;
import com.spring.entity.UserEntity;

public interface UserRepository {

    public Integer saveUser(UserEntity entity);

    public List<UserEntity> getAllUsers();

    public UserEntity getByUserId(Integer id);

    public Integer updateUser(UserEntity entity);

    public void deleteUser(Integer id);

    public UserEntity getByEmail(String email);

    public List<UserEntity> getUsersByRole(String role);

    public List<UserEntity> getUsersByRoleAndApprovalStatus(String role, String approvalStatus);
}
