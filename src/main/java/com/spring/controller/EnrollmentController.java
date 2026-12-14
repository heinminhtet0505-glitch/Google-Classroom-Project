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
import com.spring.dto.ClassroomDTO;
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.UserDTO;
import com.spring.service.ClassroomService;
import com.spring.service.EnrollmentService;
import com.spring.service.NotificationService;
import com.spring.service.UserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/enrollment")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final ClassroomService classroomService;
    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/list")
    public String getAllEnrollments(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "approved", required = false) String approved,
            @RequestParam(value = "rejected", required = false) String rejected,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER") && !ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return "redirect:/access-denied";
        }

        if ("true".equals(approved)) {
            model.addAttribute("success", "Student join request approved!");
        } else if ("true".equals(rejected)) {
            model.addAttribute("success", "Student join request declined.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        try {
            List<EnrollmentDTO> enrollList = enrollmentService.getEnrollmentsForUser(currentUser, classroomId);
            if (classroomId != null) {
                model.addAttribute("classroom", classroomService.getByClassroomId(classroomId));
            }
            if (ControllerSupport.hasRole(currentUser, "TEACHER")) {
                List<EnrollmentDTO> pendingList = classroomId != null
                        ? enrollmentService.getPendingEnrollmentsByClassroomId(classroomId)
                        : enrollmentService.getPendingEnrollmentsForTeacher(currentUser.getId());
                model.addAttribute("pendingList", pendingList);
            }
            model.addAttribute("enrollList", enrollList);
            model.addAttribute("user", currentUser);
            return "enrollment-list";
        } catch (IllegalArgumentException ex) {
            return "redirect:/classroom/list";
        } catch (SecurityException | IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    @GetMapping("/class/{classroomId}")
    public String getEnrollmentsByClass(
            @PathVariable("classroomId") Integer classroomId,
            HttpSession session,
            Model model) {
        return getAllEnrollments(classroomId, null, null, null, session, model);
    }

    @GetMapping("/form")
    public String showForm(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }
        if (classroomId != null) {
            return "redirect:/classroom/people/" + classroomId;
        }
        return "redirect:/classroom/list";
    }

    @PostMapping("/create")
    public String createEnrollment(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "studentId", required = false) Integer studentId,
            @RequestParam(value = "studentEmail", required = false) String studentEmail,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }
        if (classroomId == null) {
            return "redirect:/classroom/list";
        }

        try {
            EnrollmentDTO enrolled = enrollmentService.enrollStudentByTeacher(
                    classroomId, studentId, studentEmail, currentUser.getId());
            ClassroomDTO classroom = classroomService.getByClassroomId(classroomId);
            String className = classroom != null ? classroom.getClassName() : "Classroom";
            notificationService.notifyUser(
                    enrolled.getStudentId(),
                    "Enrolled in " + className,
                    "Your teacher added you to " + className + ".");
            return "redirect:/classroom/people/" + classroomId + "?enrolled=true";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if ("Classroom not found.".equals(ex.getMessage())) {
                return "redirect:/classroom/list";
            }
            return "redirect:/classroom/people/" + classroomId + "?error=" + ControllerSupport.encode(ex.getMessage());
        }
    }

    @PostMapping("/approve/{id}")
    public String approveEnrollment(
            @PathVariable("id") Integer id,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        try {
            EnrollmentDTO approved = enrollmentService.approveEnrollment(id, currentUser.getId());
            if ("list".equalsIgnoreCase(redirectTo)) {
                return "redirect:/enrollment/list?approved=true";
            }
            if (approved != null && approved.getClassroomId() != null) {
                return "redirect:/classroom/people/" + approved.getClassroomId() + "?approved=true";
            }
            return "redirect:/classroom/list";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return "redirect:/classroom/list?error=" + ControllerSupport.encode(ex.getMessage());
        }
    }

    @PostMapping("/reject/{id}")
    public String rejectEnrollment(
            @PathVariable("id") Integer id,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        try {
            EnrollmentDTO rejected = enrollmentService.rejectEnrollment(id, currentUser.getId());
            if ("list".equalsIgnoreCase(redirectTo)) {
                return "redirect:/enrollment/list?rejected=true";
            }
            if (rejected != null && rejected.getClassroomId() != null) {
                return "redirect:/classroom/people/" + rejected.getClassroomId() + "?rejected=true";
            }
            return "redirect:/classroom/list";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return "redirect:/classroom/list?error=" + ControllerSupport.encode(ex.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    public String cancelJoinRequest(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return "redirect:/access-denied";
        }

        try {
            enrollmentService.cancelJoinRequest(id, currentUser.getId());
            return "redirect:/classroom/list?cancelled=true";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return "redirect:/classroom/list?error=" + ControllerSupport.encode(ex.getMessage());
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteEnrollment(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        try {
            Integer classroomId = enrollmentService.removeEnrollmentAuthorized(id, currentUser);
            if (classroomId != null && ControllerSupport.hasRole(currentUser, "TEACHER")) {
                return "redirect:/classroom/people/" + classroomId + "?removed=true";
            }
            return "redirect:/classroom/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }
}
