package com.spring.controller;

import javax.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.spring.dto.UserDTO;
import com.spring.service.NotificationService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ControllerAdvice
public class GlobalModelAttributes {

    private final NotificationService notificationService;

    @ModelAttribute
    public void populateGlobalAttributes(HttpSession session, Model model) {
        if (session == null) {
            return;
        }
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser != null && currentUser.getId() != null) {
            try {
                long unreadCount = notificationService.countUnreadByUserId(currentUser.getId());
                model.addAttribute("unreadNotificationCount", unreadCount);
            } catch (Exception ignored) {
                model.addAttribute("unreadNotificationCount", 0L);
            }
        }
    }
}
