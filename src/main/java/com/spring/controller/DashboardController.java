package com.spring.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.spring.config.FileStorageHelper;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.service.AssignmentService;
import com.spring.service.ClassroomService;
import com.spring.service.EnrollmentService;
import com.spring.service.GradeService;
import com.spring.service.SubmissionService;
import com.spring.service.UserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
public class DashboardController {

    private final ClassroomService classroomService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final GradeService gradeService;
    private final UserService userService;
    private final EnrollmentService enrollmentService;

    @GetMapping({"/", "/home", "/dashboard"})
    public String dashboard(
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "joined", required = false) String joined,
            @RequestParam(value = "q", required = false) String query,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(created)) {
            model.addAttribute("success", "Classroom created successfully!");
        }
        if ("true".equals(joined)) {
            model.addAttribute("success", "You have joined the classroom successfully!");
        }

        if (ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/admin/teachers";
        }
        if (ControllerSupport.hasRole(currentUser, "TEACHER")) {
            loadTeacherDashboard(currentUser, query, model);
            return "teacher/dashboard";
        }
        loadStudentDashboard(currentUser, query, model);
        return "student/dashboard";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(
            @RequestParam(value = "q", required = false) String query,
            HttpSession session,
            Model model) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/teacher/dashboard";
        }
        loadStudentDashboard(currentUser, query, model);
        return "student/dashboard";
    }

    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(
            @RequestParam(value = "q", required = false) String query,
            HttpSession session,
            Model model) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }
        loadTeacherDashboard(currentUser, query, model);
        return "teacher/dashboard";
    }

    private void loadStudentDashboard(UserDTO currentUser, String query, Model model) {
        List<ClassroomDTO> allEnrolled = classroomService.getClassroomsForUser(currentUser);
        List<ClassroomDTO> filteredClasses = filterClasses(allEnrolled, query);
        List<AssignmentDTO> upcomingAssignments = assignmentService.getAssignmentsForUser(currentUser, null);
        Map<Integer, String> assignmentStatusMap = assignmentService.buildStatusMap(upcomingAssignments, currentUser);

        model.addAttribute("user", currentUser);
        model.addAttribute("enrolledClasses", filteredClasses);
        model.addAttribute("pendingJoinRequests", enrollmentService.getStudentJoinRequests(currentUser.getId()));
        model.addAttribute("upcomingAssignments", upcomingAssignments);
        model.addAttribute("assignmentStatusMap", assignmentStatusMap);
        model.addAttribute("searchQuery", query);
        model.addAttribute("activeNav", "home");
    }

    private void loadTeacherDashboard(UserDTO currentUser, String query, Model model) {
        List<ClassroomDTO> allTeaching = classroomService.getClassroomsForUser(currentUser);
        List<ClassroomDTO> filteredTeaching = filterClasses(allTeaching, query);
        List<AssignmentDTO> upcomingAssignments = assignmentService.getAssignmentsForUser(currentUser, null);
        List<SubmissionDTO> pending = gradeService.getPendingSubmissionsForUser(
                currentUser,
                null,
                gradeService.getGradesForUser(currentUser, null));
        Map<Integer, Integer> pendingCountByClass = enrollmentService.getPendingCountByClassroomForTeacher(currentUser.getId());
        int totalPendingJoinRequests = 0;
        for (Integer count : pendingCountByClass.values()) {
            if (count != null) {
                totalPendingJoinRequests += count;
            }
        }

        model.addAttribute("user", currentUser);
        model.addAttribute("teachingClasses", filteredTeaching);
        model.addAttribute("pendingCountByClass", pendingCountByClass);
        model.addAttribute("totalPendingJoinRequests", totalPendingJoinRequests);
        model.addAttribute("totalClassesCount", allTeaching != null ? allTeaching.size() : 0);
        model.addAttribute("totalAssignmentsCount", upcomingAssignments != null ? upcomingAssignments.size() : 0);
        model.addAttribute("pendingGradingCount", pending != null ? pending.size() : 0);
        model.addAttribute("upcomingAssignments", upcomingAssignments);
        model.addAttribute("searchQuery", query);
        model.addAttribute("activeNav", "home");
    }

    private List<ClassroomDTO> filterClasses(List<ClassroomDTO> classes, String query) {
        if (classes == null || query == null || query.trim().isEmpty()) {
            return classes != null ? classes : new ArrayList<>();
        }
        String q = query.trim().toLowerCase();
        List<ClassroomDTO> filtered = new ArrayList<>();
        for (ClassroomDTO c : classes) {
            if (c != null && ((c.getClassName() != null && c.getClassName().toLowerCase().contains(q))
                    || (c.getSubject() != null && c.getSubject().toLowerCase().contains(q))
                    || (c.getSection() != null && c.getSection().toLowerCase().contains(q))
                    || (c.getClassCode() != null && c.getClassCode().toLowerCase().contains(q)))) {
                filtered.add(c);
            }
        }
        return filtered;
    }

    @GetMapping("/profile")
    public String redirectProfile() {
        return "redirect:/settings?tab=profile";
    }

    @GetMapping("/settings")
    public String showSettings(
            @RequestParam(value = "tab", required = false, defaultValue = "profile") String tab,
            @RequestParam(value = "saved", required = false) String saved,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        UserDTO freshUser = userService.getByUserId(currentUser.getId());
        if (freshUser == null) {
            freshUser = currentUser;
        } else {
            freshUser.setPassword(null);
        }

        if ("true".equals(saved)) {
            model.addAttribute("success", "Your profile & settings have been saved.");
        }
        if (error != null && !error.isEmpty()) {
            model.addAttribute("error", error);
        }

        List<ClassroomDTO> userClasses = classroomService.getClassroomsForUser(freshUser);
        model.addAttribute("profileClassCount", userClasses != null ? userClasses.size() : 0);
        model.addAttribute("user", freshUser);
        model.addAttribute("activeTab", tab);
        model.addAttribute("activeNav", "settings");
        return "settings/index";
    }

    @PostMapping("/settings/profile")
    public String updateProfile(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam(value = "bio", required = false) String bio,
            @RequestParam(value = "avatarUrl", required = false) String avatarUrl,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            HttpServletRequest request,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        try {
            String effectiveAvatar = avatarUrl;
            if (avatarFile != null && !avatarFile.isEmpty()) {
                effectiveAvatar = FileStorageHelper.storeFile(avatarFile, request.getContextPath());
            } else if (effectiveAvatar == null || effectiveAvatar.trim().isEmpty()) {
                effectiveAvatar = currentUser.getAvatarUrl();
            }
            UserDTO updated = userService.updateProfile(currentUser.getId(), name, email, bio, effectiveAvatar);
            session.setAttribute("currentUser", updated);
            session.setAttribute("userName", updated.getName());
            return "redirect:/settings?tab=profile&saved=true";
        } catch (Exception e) {
            return "redirect:/settings?tab=profile&error=" + ControllerSupport.encode(e.getMessage());
        }
    }

    @PostMapping("/settings/password")
    public String updatePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (newPassword == null || !newPassword.equals(confirmPassword)) {
            return "redirect:/settings?tab=password&error=" + ControllerSupport.encode("New passwords do not match");
        }

        try {
            userService.changePassword(currentUser.getId(), currentPassword, newPassword);
            return "redirect:/settings?tab=password&saved=true";
        } catch (Exception e) {
            return "redirect:/settings?tab=password&error=" + ControllerSupport.encode(e.getMessage());
        }
    }

    @PostMapping("/settings/notifications")
    public String updateNotificationPreferences(
            @RequestParam(value = "emailNotifications", required = false) Boolean emailNotifications,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        UserDTO updated = userService.updateNotificationPreferences(currentUser.getId(), Boolean.TRUE.equals(emailNotifications));
        session.setAttribute("currentUser", updated);
        return "redirect:/settings?tab=notifications&saved=true";
    }
}
