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
import com.spring.dto.UserDTO;
import com.spring.entity.TeacherInvitationEntity;
import com.spring.service.TeacherInvitationService;
import com.spring.service.UserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final TeacherInvitationService invitationService;

    @GetMapping({"", "/", "/teachers"})
    public String showTeacherManagement(
            @RequestParam(value = "approved", required = false) String approved,
            @RequestParam(value = "rejected", required = false) String rejected,
            @RequestParam(value = "invited", required = false) String invited,
            @RequestParam(value = "deleted", required = false) String deleted,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }

        if ("true".equals(approved)) {
            model.addAttribute("success", "Teacher account approved and activated.");
        } else if ("true".equals(rejected)) {
            model.addAttribute("success", "Teacher registration request rejected.");
        } else if (invited != null && !invited.trim().isEmpty()) {
            model.addAttribute("success", "Teacher invitation code generated: " + invited);
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Invitation removed.");
        }

        List<UserDTO> pendingTeachers = userService.getPendingTeachers();
        List<UserDTO> activeTeachers = userService.getActiveTeachers();
        List<UserDTO> students = userService.getUsersByRole("STUDENT");
        List<TeacherInvitationEntity> invitations = invitationService.getAllInvitations();

        model.addAttribute("pendingTeachers", pendingTeachers);
        model.addAttribute("activeTeachers", activeTeachers);
        model.addAttribute("studentCount", students != null ? students.size() : 0);
        model.addAttribute("invitations", invitations);
        model.addAttribute("user", currentUser);
        model.addAttribute("activeNav", "admin");
        return "admin/teachers";
    }

    @PostMapping("/teachers/approve/{id}")
    public String approveTeacher(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }
        userService.approveTeacher(id);
        return "redirect:/admin/teachers?approved=true";
    }

    @PostMapping("/teachers/reject/{id}")
    public String rejectTeacher(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }
        userService.rejectTeacher(id);
        return "redirect:/admin/teachers?rejected=true";
    }

    @PostMapping("/invitations/create")
    public String createInvitation(
            @RequestParam(value = "invitedEmail", required = false) String invitedEmail,
            @RequestParam(value = "validDays", defaultValue = "7") int validDays,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }

        TeacherInvitationEntity invite = invitationService.createInvitation(invitedEmail, currentUser.getId(), validDays);
        return "redirect:/admin/teachers?invited=" + ControllerSupport.encode(invite.getInviteCode());
    }

    @PostMapping("/invitations/delete/{id}")
    public String deleteInvitation(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }

        invitationService.deleteInvitation(id);
        return "redirect:/admin/teachers?deleted=true";
    }
}
