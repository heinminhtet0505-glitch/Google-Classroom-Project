package com.spring.config;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.spring.entity.UserEntity;
import com.spring.repository.UserRepository;
import lombok.RequiredArgsConstructor;

/**
 * Ensures on startup:
 * 1) Any legacy plain-text passwords in the DB are upgraded to PBKDF2 hashes.
 * 2) At least one ADMIN account exists to approve Teacher requests and issue invitations.
 */
@RequiredArgsConstructor
@Component
public class AdminBootstrap implements ApplicationListener<ContextRefreshedEvent> {

    private final UserRepository userRepo;
    private volatile boolean initialized = false;

    @Transactional
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (initialized || event.getApplicationContext().getParent() != null) {
            return;
        }
        initialized = true;
        try {
            List<UserEntity> allUsers = userRepo.getAllUsers();
            boolean hasAdmin = false;
            if (allUsers != null) {
                for (UserEntity u : allUsers) {
                    if (u.getPassword() != null && !PasswordHasher.isHashed(u.getPassword())) {
                        u.setPassword(PasswordHasher.hash(u.getPassword()));
                        userRepo.updateUser(u);
                    }
                    if ("ADMIN".equalsIgnoreCase(u.getRole())) {
                        hasAdmin = true;
                    }
                }
            }
            if (!hasAdmin) {
                String adminEmail = System.getProperty("goodclassroom.admin.email", "admin@goodclassroom.com");
                String adminPass = System.getProperty("goodclassroom.admin.password", "Admin@123456");
                if (userRepo.getByEmail(adminEmail) == null) {
                    UserEntity admin = new UserEntity();
                    admin.setName("System Admin");
                    admin.setEmail(adminEmail);
                    admin.setPassword(PasswordHasher.hash(adminPass));
                    admin.setRole("ADMIN");
                    admin.setAccountStatus("ACTIVE");
                    admin.setEmailNotifications(true);
                    admin.setCreatedAt(LocalDateTime.now());
                    userRepo.saveUser(admin);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
