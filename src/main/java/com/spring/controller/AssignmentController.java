package com.spring.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
import com.spring.dto.ClassroomDTO;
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
@RequestMapping("/assignment")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final ClassroomService classroomService;
    private final EnrollmentService enrollmentService;
    private final SubmissionService submissionService;
    private final GradeService gradeService;
    private final NotificationService notificationService;

    @GetMapping({"/create", "/form"})
    public ModelAndView showCreateForm(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return new ModelAndView("redirect:/login?error=session_expired");
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return new ModelAndView("redirect:/access-denied");
        }

        AssignmentDTO dto = new AssignmentDTO();
        ClassroomDTO classroom = null;
        if (classroomId != null) {
            dto.setClassroomId(classroomId);
            classroom = classroomService.getByClassroomId(classroomId);
            if (classroom != null) {
                dto.setClassName(classroom.getClassName());
            }
        }
        dto.setPoints(100);
        dto.setStatus("POSTED");
        dto.setLatePolicy("ALLOW_LATE");

        ModelAndView mav = new ModelAndView("assignment/create", "assignObj", dto);
        mav.addObject("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        mav.addObject("selectedClassroomId", classroomId);
        mav.addObject("classroom", classroom);
        mav.addObject("activeNav", "assignments");
        return mav;
    }

    @PostMapping("/create")
    public String createAssignment(
            @Valid @ModelAttribute("assignObj") AssignmentDTO obj,
            BindingResult bindingResult,
            @RequestParam(value = "attachmentFile", required = false) MultipartFile attachmentFile,
            @RequestParam(value = "action", required = false, defaultValue = "assign") String action,
            HttpServletRequest request,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        if (bindingResult.hasErrors()) {
            populateCreateModel(obj, currentUser.getId(), model);
            return "assignment/create";
        }

        try {
            if (attachmentFile != null && !attachmentFile.isEmpty()) {
                obj.setAttachmentUrl(FileStorageHelper.storeFile(attachmentFile, request.getContextPath()));
            }
            assignmentService.createAssignmentForTeacher(obj, currentUser, action);
            boolean isDraft = "draft".equalsIgnoreCase(action);
            if (obj.getClassroomId() != null) {
                return "redirect:/classroom/classwork/" + obj.getClassroomId() + (isDraft ? "?draft=true" : "?created=true");
            }
            return "redirect:/assignment/list?created=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", "Error creating assignment: " + e.getMessage());
            populateCreateModel(obj, currentUser.getId(), model);
            return "assignment/create";
        }
    }

    @GetMapping({"", "/", "/list"})
    public String getAllAssignments(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(created)) {
            model.addAttribute("success", "Assignment created and students notified!");
        } else if ("true".equals(updated)) {
            model.addAttribute("success", "Assignment updated successfully!");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Assignment deleted.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        try {
            List<ClassroomDTO> userClassrooms = classroomService.getClassroomsForUser(currentUser);
            List<AssignmentDTO> assignList = assignmentService.getAssignmentsForUser(currentUser, classroomId);
            ClassroomDTO classroom = classroomId != null ? classroomService.getByClassroomId(classroomId) : null;
            Map<Integer, String> statusMap = assignmentService.buildStatusMap(assignList, currentUser);
            Map<Integer, Integer> submissionCountMap = ControllerSupport.hasRole(currentUser, "STUDENT")
                    ? new HashMap<>()
                    : assignmentService.buildSubmissionCountMap(assignList);

            model.addAttribute("classroom", classroom);
            model.addAttribute("assignList", assignList);
            model.addAttribute("statusMap", statusMap);
            model.addAttribute("submissionCountMap", submissionCountMap);
            model.addAttribute("classrooms", userClassrooms);
            model.addAttribute("selectedClassroomId", classroomId);
            model.addAttribute("user", currentUser);
            model.addAttribute("activeNav", "assignments");
            return "assignment/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            return "redirect:/assignment/list";
        }
    }

    @GetMapping("/getbyid/{id}")
    public String getByAssignmentId(@PathVariable("id") Integer id, HttpSession session, Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        AssignmentDTO obj = assignmentService.getByAssignmentId(id);
        if (obj == null || !classroomService.isTeacherOwner(obj.getClassroomId(), currentUser.getId())) {
            return "redirect:/access-denied";
        }
        m.addAttribute("obj", obj);
        if (obj.getClassroomId() != null) {
            m.addAttribute("classroom", classroomService.getByClassroomId(obj.getClassroomId()));
        }
        m.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        m.addAttribute("activeNav", "assignments");
        return "assignment/edit";
    }

    @PostMapping("/update")
    public String updateAssignment(
            @Valid @ModelAttribute("obj") AssignmentDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "attachmentFile", required = false) MultipartFile attachmentFile,
            @RequestParam(value = "action", required = false, defaultValue = "assign") String action,
            HttpServletRequest request,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("obj", dto);
            if (dto.getClassroomId() != null) {
                model.addAttribute("classroom", classroomService.getByClassroomId(dto.getClassroomId()));
            }
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            model.addAttribute("activeNav", "assignments");
            return "assignment/edit";
        }

        try {
            if (attachmentFile != null && !attachmentFile.isEmpty()) {
                dto.setAttachmentUrl(FileStorageHelper.storeFile(attachmentFile, request.getContextPath()));
            }
            assignmentService.updateAssignmentForTeacher(dto, currentUser, action);
            if (dto.getClassroomId() != null) {
                return "redirect:/classroom/classwork/" + dto.getClassroomId() + "?updated=true";
            }
            return "redirect:/assignment/list?updated=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", "Error updating assignment: " + e.getMessage());
            model.addAttribute("obj", dto);
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            return "assignment/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteAssignment(
            @PathVariable("id") Integer id,
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        try {
            assignmentService.deleteAssignmentForTeacher(id, currentUser);
            if (classroomId != null) {
                return "redirect:/classroom/classwork/" + classroomId + "?deleted=true";
            }
            return "redirect:/assignment/list?deleted=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    private void populateCreateModel(AssignmentDTO obj, Integer teacherId, Model model) {
        model.addAttribute("assignObj", obj);
        model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(teacherId));
        model.addAttribute("selectedClassroomId", obj.getClassroomId());
        if (obj.getClassroomId() != null) {
            model.addAttribute("classroom", classroomService.getByClassroomId(obj.getClassroomId()));
        }
        model.addAttribute("activeNav", "assignments");
    }
}
