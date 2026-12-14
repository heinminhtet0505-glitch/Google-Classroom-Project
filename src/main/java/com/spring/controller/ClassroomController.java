package com.spring.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import org.springframework.web.servlet.ModelAndView;
import com.spring.dto.AnnouncementDTO;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.CommentDTO;
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.JoinClassDTO;
import com.spring.dto.MaterialDTO;
import com.spring.dto.UserDTO;
import com.spring.service.AnnouncementService;
import com.spring.service.AssignmentService;
import com.spring.service.ClassroomService;
import com.spring.service.CommentService;
import com.spring.service.EnrollmentService;
import com.spring.service.GradeService;
import com.spring.service.MaterialService;
import com.spring.service.SubmissionService;
import com.spring.service.UserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/classroom")
public class ClassroomController {

    private final ClassroomService classroomService;
    private final EnrollmentService enrollmentService;
    private final AnnouncementService announcementService;
    private final CommentService commentService;
    private final AssignmentService assignmentService;
    private final MaterialService materialService;
    private final SubmissionService submissionService;
    private final GradeService gradeService;
    private final UserService userService;

    @GetMapping({"/create", "/form"})
    public ModelAndView showCreateForm(HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return new ModelAndView("redirect:/login?error=session_expired");
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return new ModelAndView("redirect:/access-denied");
        }
        ModelAndView mav = new ModelAndView("classroom/create", "classObj", new ClassroomDTO());
        mav.addObject("activeNav", "classes");
        return mav;
    }

    @PostMapping("/create")
    public String createClassroom(
            @Valid @ModelAttribute("classObj") ClassroomDTO classObj,
            BindingResult bindingResult,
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
            model.addAttribute("classObj", classObj);
            model.addAttribute("activeNav", "classes");
            return "classroom/create";
        }

        try {
            classObj.setTeacherId(currentUser.getId());
            classObj.setTeacherName(currentUser.getName());
            if (classObj.getThemeColor() == null || classObj.getThemeColor().trim().isEmpty()) {
                classObj.setThemeColor("#10b981");
            }
            Integer newId = classroomService.saveClassroom(classObj);
            if (newId != null) {
                return "redirect:/classroom/stream/" + newId + "?created=true";
            }
            return "redirect:/classroom/list?created=true";
        } catch (Exception e) {
            model.addAttribute("error", "Error creating class: " + e.getMessage());
            model.addAttribute("classObj", classObj);
            model.addAttribute("activeNav", "classes");
            return "classroom/create";
        }
    }

    @GetMapping("/join")
    public ModelAndView showJoinForm(HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return new ModelAndView("redirect:/login?error=session_expired");
        }
        if (!ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return new ModelAndView("redirect:/access-denied");
        }
        ModelAndView mav = new ModelAndView("classroom/join", "joinObj", new JoinClassDTO());
        mav.addObject("activeNav", "classes");
        return mav;
    }

    @PostMapping("/join")
    public String joinClassroom(
            @Valid @ModelAttribute("joinObj") JoinClassDTO joinObj,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "STUDENT")) {
            return "redirect:/access-denied";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("joinObj", joinObj);
            model.addAttribute("activeNav", "classes");
            return "classroom/join";
        }

        try {
            enrollmentService.joinClass(joinObj.getClassCode().trim(), currentUser.getId());
            return "redirect:/classroom/list?requested=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("joinObj", joinObj);
            model.addAttribute("activeNav", "classes");
            return "classroom/join";
        }
    }

    @GetMapping({"", "/", "/list", "/index"})
    public String getClassList(
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "joined", required = false) String joined,
            @RequestParam(value = "requested", required = false) String requested,
            @RequestParam(value = "cancelled", required = false) String cancelled,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "view", required = false) String view,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(created)) {
            model.addAttribute("success", "Classroom created successfully!");
        } else if ("true".equals(joined)) {
            model.addAttribute("success", "You have joined the classroom successfully!");
        } else if ("true".equals(requested)) {
            model.addAttribute("success", "Join request sent! Waiting for teacher approval before you can enter the classroom.");
        } else if ("true".equals(cancelled)) {
            model.addAttribute("success", "Join request removed.");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Classroom deleted successfully.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        List<ClassroomDTO> teachingClasses = ControllerSupport.hasRole(currentUser, "TEACHER")
                ? filterClasses(classroomService.getClassroomsForUser(currentUser), query)
                : new ArrayList<>();
        List<ClassroomDTO> enrolledClasses = ControllerSupport.hasRole(currentUser, "STUDENT")
                ? filterClasses(classroomService.getClassroomsForUser(currentUser), query)
                : new ArrayList<>();

        if (ControllerSupport.hasRole(currentUser, "TEACHER")) {
            Map<Integer, Integer> pendingCountByClass = enrollmentService.getPendingCountByClassroomForTeacher(currentUser.getId());
            int totalPending = 0;
            for (Integer count : pendingCountByClass.values()) {
                if (count != null) {
                    totalPending += count;
                }
            }
            model.addAttribute("pendingCountByClass", pendingCountByClass);
            model.addAttribute("totalPendingJoinRequests", totalPending);
        } else if (ControllerSupport.hasRole(currentUser, "STUDENT")) {
            model.addAttribute("pendingJoinRequests", enrollmentService.getStudentJoinRequests(currentUser.getId()));
        }

        model.addAttribute("teachingClasses", teachingClasses);
        model.addAttribute("enrolledClasses", enrolledClasses);
        model.addAttribute("user", currentUser);
        model.addAttribute("searchQuery", query);
        model.addAttribute("joinObj", new JoinClassDTO());
        model.addAttribute("activeNav", "teaching".equals(view) ? "teaching" : "classes");

        return "classroom/index";
    }

    @GetMapping("/stream/{id}")
    public String showClassroomStream(
            @PathVariable("id") Integer id,
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "joined", required = false) String joined,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "posted", required = false) String posted,
            @RequestParam(value = "commented", required = false) String commented,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        ClassroomDTO classroom = classroomService.getByClassroomId(id);
        if (classroom == null) {
            return "redirect:/classroom/list";
        }
        if (!classroomService.hasUserAccess(id, currentUser)) {
            return "redirect:/access-denied";
        }

        if ("true".equals(created)) {
            model.addAttribute("success", "Classroom created! Share the class code with your students.");
        } else if ("true".equals(joined)) {
            model.addAttribute("success", "Welcome! You joined " + classroom.getClassName() + ".");
        } else if ("true".equals(updated)) {
            model.addAttribute("success", "Classroom updated successfully!");
        } else if ("true".equals(posted)) {
            model.addAttribute("success", "Announcement posted to stream.");
        } else if ("true".equals(commented)) {
            model.addAttribute("success", "Comment added.");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Removed from stream.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        List<AnnouncementDTO> announcements = announcementService.getAnnouncementsByClassroomId(id);
        Map<Integer, List<CommentDTO>> commentsMap = announcementService.buildCommentsMap(announcements);
        List<AssignmentDTO> assignments = assignmentService.getAssignmentsForUser(currentUser, id);
        List<EnrollmentDTO> enrollments = enrollmentService.getEnrollmentsByClassroomId(id);
        Map<Integer, String> assignmentStatusMap = assignmentService.buildStatusMap(assignments, currentUser);

        model.addAttribute("classroom", classroom);
        model.addAttribute("announcements", announcements);
        model.addAttribute("commentsMap", commentsMap);
        model.addAttribute("upcomingAssignments", assignments);
        model.addAttribute("assignmentStatusMap", assignmentStatusMap);
        model.addAttribute("studentCount", enrollments != null ? enrollments.size() : 0);
        if (ControllerSupport.hasRole(currentUser, "TEACHER")
                && currentUser.getId().equals(classroom.getTeacherId())) {
            List<EnrollmentDTO> pendingRequests = enrollmentService.getPendingEnrollmentsByClassroomId(id);
            model.addAttribute("pendingJoinCount", pendingRequests != null ? pendingRequests.size() : 0);
        }
        model.addAttribute("announcementObj", new AnnouncementDTO());
        model.addAttribute("activeTab", "stream");
        model.addAttribute("activeNav", "classes");
        model.addAttribute("user", currentUser);

        return "classroom/stream";
    }

    @GetMapping("/classwork/{id}")
    public String showClassroomClasswork(
            @PathVariable("id") Integer id,
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "draft", required = false) String draft,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "deleted", required = false) String deleted,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        ClassroomDTO classroom = classroomService.getByClassroomId(id);
        if (classroom == null) {
            return "redirect:/classroom/list";
        }
        if (!classroomService.hasUserAccess(id, currentUser)) {
            return "redirect:/access-denied";
        }

        if ("true".equals(created)) {
            model.addAttribute("success", "Assignment posted and students notified!");
        } else if ("true".equals(draft)) {
            model.addAttribute("success", "Assignment saved as draft.");
        } else if ("true".equals(updated)) {
            model.addAttribute("success", "Assignment updated successfully!");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Assignment deleted.");
        }

        List<AssignmentDTO> assignments = assignmentService.getAssignmentsForUser(currentUser, id);
        List<MaterialDTO> materials = materialService.getMaterialsByClassroomId(id);
        Map<Integer, String> assignmentStatusMap = assignmentService.buildStatusMap(assignments, currentUser);
        Map<Integer, Integer> submissionCountMap = ControllerSupport.hasRole(currentUser, "TEACHER")
                ? assignmentService.buildSubmissionCountMap(assignments)
                : new java.util.HashMap<>();

        model.addAttribute("classroom", classroom);
        model.addAttribute("assignments", assignments);
        model.addAttribute("materials", materials);
        model.addAttribute("assignmentStatusMap", assignmentStatusMap);
        model.addAttribute("submissionCountMap", submissionCountMap);
        model.addAttribute("activeTab", "classwork");
        model.addAttribute("activeNav", "classes");
        model.addAttribute("user", currentUser);

        return "classroom/classwork";
    }

    @GetMapping("/people/{id}")
    public String showClassroomPeople(
            @PathVariable("id") Integer id,
            @RequestParam(value = "enrolled", required = false) String enrolled,
            @RequestParam(value = "approved", required = false) String approved,
            @RequestParam(value = "rejected", required = false) String rejected,
            @RequestParam(value = "removed", required = false) String removed,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        ClassroomDTO classroom = classroomService.getByClassroomId(id);
        if (classroom == null) {
            return "redirect:/classroom/list";
        }
        if (!classroomService.hasUserAccess(id, currentUser)) {
            return "redirect:/access-denied";
        }

        if ("true".equals(enrolled)) {
            model.addAttribute("success", "Student enrolled in the classroom!");
        } else if ("true".equals(approved)) {
            model.addAttribute("success", "Student join request approved!");
        } else if ("true".equals(rejected)) {
            model.addAttribute("success", "Student join request declined.");
        } else if ("true".equals(removed)) {
            model.addAttribute("success", "Student removed from the classroom.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        List<EnrollmentDTO> enrollments = enrollmentService.getEnrollmentsByClassroomId(id);
        if (ControllerSupport.hasRole(currentUser, "TEACHER")
                && currentUser.getId().equals(classroom.getTeacherId())) {
            model.addAttribute("availableStudents", enrollmentService.getAvailableStudentsForClassroom(id));
            model.addAttribute("pendingEnrollments", enrollmentService.getPendingEnrollmentsByClassroomId(id));
        }

        model.addAttribute("classroom", classroom);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("activeTab", "people");
        model.addAttribute("activeNav", "classes");
        model.addAttribute("user", currentUser);

        return "classroom/people";
    }

    @GetMapping("/calendar")
    public String showCalendar(HttpSession session, Model model) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        model.addAttribute("assignments", assignmentService.getAssignmentsForUser(currentUser, null));
        model.addAttribute("user", currentUser);
        model.addAttribute("activeNav", "calendar");
        return "classroom/calendar";
    }

    @GetMapping("/getbyid/{id}")
    public String getByClassroomId(@PathVariable("id") Integer id, HttpSession session, Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        ClassroomDTO obj = classroomService.getByClassroomId(id);
        if (obj == null) {
            return "redirect:/classroom/list";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER") || !currentUser.getId().equals(obj.getTeacherId())) {
            return "redirect:/access-denied";
        }

        m.addAttribute("obj", obj);
        m.addAttribute("activeNav", "classes");
        return "classroom/edit";
    }

    @PostMapping("/update")
    public String updateClassroom(
            @Valid @ModelAttribute("obj") ClassroomDTO dto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }
        if (dto.getId() == null) {
            return "redirect:/classroom/list";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("obj", dto);
            model.addAttribute("activeNav", "classes");
            return "classroom/edit";
        }

        try {
            classroomService.updateOwnedClassroom(dto, currentUser.getId());
            return "redirect:/classroom/stream/" + dto.getId() + "?updated=true";
        } catch (IllegalArgumentException ex) {
            return "redirect:/classroom/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteClassroom(@PathVariable("id") Integer id, HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        ClassroomDTO obj = classroomService.getByClassroomId(id);
        if (obj != null) {
            if (!ControllerSupport.hasRole(currentUser, "TEACHER") || !currentUser.getId().equals(obj.getTeacherId())) {
                return "redirect:/access-denied";
            }
            classroomService.deleteClassroom(id);
            return "redirect:/classroom/list?deleted=true";
        }
        return "redirect:/classroom/list";
    }

    private List<ClassroomDTO> filterClasses(List<ClassroomDTO> classes, String query) {
        if (classes == null || query == null || query.trim().isEmpty()) {
            return classes != null ? classes : new ArrayList<>();
        }
        String q = query.trim().toLowerCase();
        List<ClassroomDTO> result = new ArrayList<>();
        for (ClassroomDTO c : classes) {
            if (c != null && ((c.getClassName() != null && c.getClassName().toLowerCase().contains(q))
                    || (c.getSubject() != null && c.getSubject().toLowerCase().contains(q))
                    || (c.getSection() != null && c.getSection().toLowerCase().contains(q))
                    || (c.getClassCode() != null && c.getClassCode().toLowerCase().contains(q)))) {
                result.add(c);
            }
        }
        return result;
    }
}
