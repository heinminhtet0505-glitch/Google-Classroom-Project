package com.spring.controller;

import java.util.List;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.spring.dto.NotificationDTO;
import com.spring.dto.UserDTO;
import com.spring.service.NotificationService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping({"", "/", "/list"})
    public String getAllNotifications(
            @RequestParam(value = "read", required = false) String read,
            @RequestParam(value = "readAll", required = false) String readAll,
            @RequestParam(value = "deleted", required = false) String deleted,
            HttpSession session,
            Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if ("true".equals(read)) {
            m.addAttribute("success", "Notification marked as read.");
        } else if ("true".equals(readAll)) {
            m.addAttribute("success", "All notifications marked as read.");
        } else if ("true".equals(deleted)) {
            m.addAttribute("success", "Notification deleted.");
        }

        List<NotificationDTO> notiList = notificationService.getNotificationsByUserId(currentUser.getId());
        m.addAttribute("notiList", notiList);
        m.addAttribute("user", currentUser);
        m.addAttribute("activeNav", "notifications");
        return "notification/list";
    }

    @GetMapping("/read/{id}")
    public String markAsReadGet(@PathVariable("id") Integer id, HttpSession session) {
        return doMarkAsRead(id, session);
    }

    @PostMapping("/read/{id}")
    public String markAsReadPost(@PathVariable("id") Integer id, HttpSession session) {
        return doMarkAsRead(id, session);
    }

    private String doMarkAsRead(Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        notificationService.markAsRead(id, currentUser.getId());
        return "redirect:/notification/list?read=true";
    }

    @GetMapping("/read-all")
    public String markAllAsReadGet(HttpSession session) {
        return doMarkAllAsRead(session);
    }

    @PostMapping("/read-all")
    public String markAllAsReadPost(HttpSession session) {
        return doMarkAllAsRead(session);
    }

    private String doMarkAllAsRead(HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        notificationService.markAllAsRead(currentUser.getId());
        return "redirect:/notification/list?readAll=true";
    }

    @GetMapping("/delete/{id}")
    public String deleteNotificationGet(@PathVariable("id") Integer id, HttpSession session) {
        return doDeleteNotification(id, session);
    }

    @PostMapping("/delete/{id}")
    public String deleteNotificationPost(@PathVariable("id") Integer id, HttpSession session) {
        return doDeleteNotification(id, session);
    }

    private String doDeleteNotification(Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        notificationService.deleteForUser(id, currentUser.getId());
        return "redirect:/notification/list?deleted=true";
    }
}
