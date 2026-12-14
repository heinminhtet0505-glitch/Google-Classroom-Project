package com.spring.controller;

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import com.spring.config.FileStorageHelper;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.service.AssignmentService;
import com.spring.service.ClassroomService;
import com.spring.service.EnrollmentService;
import com.spring.service.GradeService;
import com.spring.service.NotificationService;
import com.spring.service.SubmissionService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/submission")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final AssignmentService assignmentService;
    private final GradeService gradeService;
    private final EnrollmentService enrollmentService;
    private final ClassroomService classroomService;
    private final NotificationService notificationService;

    @GetMapping({"/submit/{assignmentId}", "/submit"})
    public ModelAndView showSubmitForm(
            @PathVariable(value = "assignmentId", required = false) Integer pathAssignmentId,
            @RequestParam(value = "assignmentId", required = false) Integer paramAssignmentId,
            @RequestParam(value = "submitted", required = false) String submitted,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return new ModelAndView("redirect:/login?error=session_expired");
        }
        if (!ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return new ModelAndView("redirect:/access-denied");
        }

        Integer assignmentId = pathAssignmentId != null ? pathAssignmentId : paramAssignmentId;
        AssignmentDTO assignment = null;
        if (assignmentId != null) {
            assignment = assignmentService.getByAssignmentId(assignmentId);
            if (assignment == null) {
                return new ModelAndView("redirect:/assignment/list");
            }
            if (!submissionService.isStudentEnrolled(currentUser.getId(), assignment.getClassroomId())
                    || "DRAFT".equalsIgnoreCase(assignment.getStatus())) {
                return new ModelAndView("redirect:/access-denied");
            }
        }

        SubmissionDTO subObj = new SubmissionDTO();
        GradeDTO grade = null;
        if (assignmentId != null) {
            subObj.setAssignmentId(assignmentId);
            SubmissionDTO existing = submissionService.getByAssignmentAndStudent(assignmentId, currentUser.getId());
            if (existing != null) {
                subObj = existing;
                grade = gradeService.getBySubmissionId(existing.getId());
            }
        }

        if ("true".equals(submitted) && subObj.getId() != null && assignment != null) {
            ModelAndView confirmMav = new ModelAndView("submission/submitted", "subObj", subObj);
            confirmMav.addObject("assignment", assignment);
            confirmMav.addObject("grade", grade);
            confirmMav.addObject("isLateBlocked", submissionService.isLateBlocked(assignment));
            confirmMav.addObject("isLockedByGrade", grade != null);
            confirmMav.addObject("activeNav", "assignments");
            return confirmMav;
        }

        ModelAndView mav = new ModelAndView("submission/submit", "subObj", subObj);
        mav.addObject("assignment", assignment);
        mav.addObject("grade", grade);
        mav.addObject("isPastDue", submissionService.isPastDue(assignment));
        mav.addObject("isLateBlocked", submissionService.isLateBlocked(assignment));
        mav.addObject("isLockedByGrade", grade != null);
        mav.addObject("assignments", submissionService.getFilterAssignmentsForUser(currentUser));
        mav.addObject("activeNav", "assignments");
        return mav;
    }

    @PostMapping("/submit")
    public String submitAssignment(
            @ModelAttribute("subObj") SubmissionDTO obj,
            @RequestParam(value = "submissionFile", required = false) MultipartFile submissionFile,
            HttpServletRequest request,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return "redirect:/access-denied";
        }

        try {
            if (submissionFile != null && !submissionFile.isEmpty()) {
                obj.setFileUrl(FileStorageHelper.storeFile(submissionFile, request.getContextPath()));
            }
            submissionService.submitWork(obj, currentUser);
            return "redirect:/submission/submit/" + obj.getAssignmentId() + "?submitted=true";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            populateSubmitModel(obj, currentUser, model);
            return "submission/submit";
        } catch (Exception e) {
            model.addAttribute("error", "Error submitting assignment: " + e.getMessage());
            populateSubmitModel(obj, currentUser, model);
            return "submission/submit";
        }
    }

    @GetMapping({"", "/", "/list"})
    public String getAllSubmissions(
            @RequestParam(value = "assignmentId", required = false) Integer assignmentId,
            @RequestParam(value = "submitted", required = false) String submitted,
            @RequestParam(value = "unsubmitted", required = false) String unsubmitted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(submitted)) {
            model.addAttribute("success", "Your assignment was submitted successfully!");
        } else if ("true".equals(unsubmitted)) {
            model.addAttribute("success", "Submission removed. You can submit again anytime.");
        }
        if ("already_graded".equals(error)) {
            model.addAttribute("error", "Graded submissions cannot be deleted or modified.");
        } else if ("deadline_closed".equals(error)) {
            model.addAttribute("error", "Deadline has passed and late changes are blocked for this assignment.");
        }

        try {
            List<SubmissionDTO> subList = submissionService.getSubmissionsForUser(currentUser, assignmentId);
            List<AssignmentDTO> filterAssignments = submissionService.getFilterAssignmentsForUser(currentUser);
            Map<Integer, GradeDTO> gradeMap = submissionService.buildGradeMap(subList);
            if (assignmentId != null && !ControllerSupport.hasRole(currentUser, "STUDENT")) {
                model.addAttribute("assignment", assignmentService.getByAssignmentId(assignmentId));
            }
            model.addAttribute("subList", subList);
            model.addAttribute("gradeMap", gradeMap);
            model.addAttribute("assignments", filterAssignments);
            model.addAttribute("selectedAssignmentId", assignmentId);
            model.addAttribute("user", currentUser);
            model.addAttribute("activeNav", "submissions");
            return "submission/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    @GetMapping("/getbyid/{id}")
    public String getBySubmissionId(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        SubmissionDTO obj = submissionService.getBySubmissionId(id);
        if (obj == null) {
            return "redirect:/submission/list";
        }
        if (ControllerSupport.hasRole(currentUser, "STUDENT")) {
            if (!currentUser.getId().equals(obj.getStudentId())) {
                return "redirect:/access-denied";
            }
            return "redirect:/submission/submit/" + obj.getAssignmentId();
        }
        if (ControllerSupport.hasRole(currentUser, "TEACHER")) {
            if (!classroomService.isTeacherOwner(obj.getClassroomId(), currentUser.getId())) {
                return "redirect:/access-denied";
            }
            return "redirect:/grade/create?submissionId=" + id;
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/delete/{id}")
    public String deleteSubmission(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        SubmissionDTO existing = submissionService.getBySubmissionId(id);
        if (existing == null) {
            return "redirect:/submission/list";
        }

        try {
            Integer assignmentId = submissionService.deleteSubmissionAuthorized(id, currentUser);
            if (ControllerSupport.hasRole(currentUser, "STUDENT")) {
                return "redirect:/submission/list?unsubmitted=true";
            }
            return "redirect:/submission/list" + (assignmentId != null ? "?assignmentId=" + assignmentId : "");
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalStateException ex) {
            if (ControllerSupport.hasRole(currentUser, "TEACHER") && existing.getAssignmentId() != null) {
                return "redirect:/submission/list?assignmentId=" + existing.getAssignmentId() + "&error=" + ex.getMessage();
            }
            return "redirect:/submission/list?error=" + ex.getMessage();
        }
    }

    private void populateSubmitModel(SubmissionDTO obj, UserDTO student, Model model) {
        model.addAttribute("subObj", obj);
        AssignmentDTO assignment = obj != null && obj.getAssignmentId() != null
                ? assignmentService.getByAssignmentId(obj.getAssignmentId())
                : null;
        boolean lockedByGrade = false;
        if (obj != null && obj.getAssignmentId() != null && student != null) {
            SubmissionDTO existing = submissionService.getByAssignmentAndStudent(obj.getAssignmentId(), student.getId());
            if (existing != null) {
                GradeDTO grade = gradeService.getBySubmissionId(existing.getId());
                model.addAttribute("grade", grade);
                lockedByGrade = (grade != null);
                if (obj.getId() == null) {
                    obj.setId(existing.getId());
                    obj.setStatus(existing.getStatus());
                    obj.setSubmittedAt(existing.getSubmittedAt());
                }
            }
        }
        model.addAttribute("assignment", assignment);
        model.addAttribute("isPastDue", submissionService.isPastDue(assignment));
        model.addAttribute("isLateBlocked", submissionService.isLateBlocked(assignment));
        model.addAttribute("isLockedByGrade", lockedByGrade);
        model.addAttribute("assignments", submissionService.getFilterAssignmentsForUser(student));
        model.addAttribute("activeNav", "assignments");
    }
}
