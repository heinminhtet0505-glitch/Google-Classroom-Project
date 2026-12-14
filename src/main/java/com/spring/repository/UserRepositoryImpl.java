package com.spring.repository;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.UserEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveUser(UserEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<UserEntity> getAllUsers() {
        return getSession().createQuery("from UserEntity", UserEntity.class).getResultList();
    }

    @Override
    public UserEntity getByUserId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(UserEntity.class, id);
    }

    @Override
    public Integer updateUser(UserEntity entity) {
        UserEntity updatedEntity = (UserEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteUser(Integer id) {
        if (id == null) {
            return;
        }
        UserEntity entity = getSession().get(UserEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public UserEntity getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return getSession().createQuery("from UserEntity where email = :email", UserEntity.class)
                .setParameter("email", email.trim())
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<UserEntity> getUsersByRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return getSession().createQuery(
                        "from UserEntity where upper(role) = :role order by id desc",
                        UserEntity.class)
                .setParameter("role", role.trim().toUpperCase())
                .getResultList();
    }

    @Override
    public List<UserEntity> getUsersByRoleAndApprovalStatus(String role, String approvalStatus) {
        if (role == null || role.trim().isEmpty() || approvalStatus == null || approvalStatus.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return getSession().createQuery(
                        "from UserEntity where upper(role) = :role and upper(approvalStatus) = :status order by id desc",
                        UserEntity.class)
                .setParameter("role", role.trim().toUpperCase())
                .setParameter("status", approvalStatus.trim().toUpperCase())
                .getResultList();
    }
}
