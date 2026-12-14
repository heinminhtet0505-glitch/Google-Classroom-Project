package com.spring.controller;

import java.util.List;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.service.ClassroomService;
import com.spring.service.EnrollmentService;
import com.spring.service.GradeService;
import com.spring.service.NotificationService;
import com.spring.service.SubmissionService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/grade")
public class GradeController {

    private final GradeService gradeService;
    private final SubmissionService submissionService;
    private final ClassroomService classroomService;
    private final EnrollmentService enrollmentService;
    private final NotificationService notificationService;

    @GetMapping({"", "/", "/list"})
    public String getAllGrades(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "graded", required = false) String graded,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(graded)) {
            model.addAttribute("success", "Grade saved and student notified!");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Grade deleted.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        try {
            List<ClassroomDTO> userClassrooms = classroomService.getClassroomsForUser(currentUser);
            List<GradeDTO> gradeList = gradeService.getGradesForUser(currentUser, classroomId);
            List<SubmissionDTO> pendingSubmissions = gradeService.getPendingSubmissionsForUser(currentUser, classroomId, gradeList);
            ClassroomDTO selectedClassroom = classroomId != null ? classroomService.getByClassroomId(classroomId) : null;

            model.addAttribute("gradeList", gradeList);
            model.addAttribute("pendingSubmissions", pendingSubmissions);
            model.addAttribute("classrooms", userClassrooms);
            model.addAttribute("selectedClassroomId", classroomId);
            model.addAttribute("classroom", selectedClassroom);
            model.addAttribute("user", currentUser);
            model.addAttribute("activeNav", "grades");
            return "grade/list";
        } catch (SecurityException | IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    @GetMapping({"/create", "/form"})
    public ModelAndView showForm(
            @RequestParam(value = "submissionId", required = false) Integer submissionId,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return new ModelAndView("redirect:/login?error=session_expired");
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return new ModelAndView("redirect:/access-denied");
        }

        GradeDTO dto = new GradeDTO();
        SubmissionDTO submission = null;
        if (submissionId != null) {
            submission = submissionService.getBySubmissionId(submissionId);
            if (submission == null || !gradeService.isTeacherAllowedToGrade(submission, currentUser.getId())) {
                return new ModelAndView("redirect:/access-denied");
            }
            GradeDTO existing = gradeService.getBySubmissionId(submissionId);
            if (existing != null) {
                dto = existing;
            } else {
                dto.setSubmissionId(submissionId);
            }
        }

        ModelAndView mav = new ModelAndView("grade/form", "gradeObj", dto);
        mav.addObject("submission", submission);
        mav.addObject("submissions", gradeService.getTeacherGradeableSubmissions(currentUser.getId()));
        mav.addObject("activeNav", "grades");
        return mav;
    }

    @PostMapping({"/create", "/save"})
    public String createGrade(
            @ModelAttribute("gradeObj") GradeDTO obj,
            HttpSession session,
            Model model) {
        return saveOrUpdateGradeForm(obj, session, model);
    }

    @GetMapping("/getbyid/{id}")
    public String getByGradeId(@PathVariable("id") Integer id, HttpSession session, Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        GradeDTO obj = gradeService.getByGradeId(id);
        if (obj == null || !classroomService.isTeacherOwner(obj.getClassroomId(), currentUser.getId())) {
            return "redirect:/access-denied";
        }
        m.addAttribute("gradeObj", obj);
        if (obj.getSubmissionId() != null) {
            m.addAttribute("submission", submissionService.getBySubmissionId(obj.getSubmissionId()));
        }
        m.addAttribute("submissions", gradeService.getTeacherGradeableSubmissions(currentUser.getId()));
        m.addAttribute("activeNav", "grades");
        return "grade/form";
    }

    @PostMapping("/update")
    public String updateGrade(@ModelAttribute("gradeObj") GradeDTO dto, HttpSession session, Model model) {
        return saveOrUpdateGradeForm(dto, session, model);
    }

    private String saveOrUpdateGradeForm(GradeDTO dto, HttpSession session, Model model) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        try {
            gradeService.saveOrUpdateGrade(dto, currentUser);
            return "redirect:/grade/list?graded=true";
        } catch (SecurityException | IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return reloadGradeFormWithError(dto, currentUser.getId(), model);
        }
    }

    private String reloadGradeFormWithError(GradeDTO obj, Integer teacherId, Model model) {
        model.addAttribute("gradeObj", obj);
        model.addAttribute("submissions", gradeService.getTeacherGradeableSubmissions(teacherId));
        model.addAttribute("activeNav", "grades");
        if (obj != null && obj.getSubmissionId() != null) {
            model.addAttribute("submission", submissionService.getBySubmissionId(obj.getSubmissionId()));
        }
        return "grade/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteGrade(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        try {
            gradeService.deleteGradeAuthorized(id, currentUser.getId());
            return "redirect:/grade/list?deleted=true";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        }
    }
}
