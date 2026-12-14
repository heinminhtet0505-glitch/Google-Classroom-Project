package com.spring.controller;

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
import com.spring.dto.AnnouncementDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;
import com.spring.service.AnnouncementService;
import com.spring.service.ClassroomService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/announcement")
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final ClassroomService classroomService;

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

        AnnouncementDTO dto = new AnnouncementDTO();
        if (classroomId != null) {
            dto.setClassroomId(classroomId);
        }

        ModelAndView mav = new ModelAndView("announcement/create", "announcementObj", dto);
        mav.addObject("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        mav.addObject("selectedClassroomId", classroomId);
        mav.addObject("activeNav", "classes");
        return mav;
    }

    @PostMapping("/create")
    public String createAnnouncement(
            @Valid @ModelAttribute("announcementObj") AnnouncementDTO obj,
            BindingResult bindingResult,
            @RequestParam(value = "attachmentFile", required = false) MultipartFile attachmentFile,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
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
            model.addAttribute("announcementObj", obj);
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            model.addAttribute("selectedClassroomId", obj.getClassroomId());
            model.addAttribute("activeNav", "classes");
            return "announcement/create";
        }

        try {
            if (attachmentFile != null && !attachmentFile.isEmpty()) {
                obj.setAttachmentUrl(FileStorageHelper.storeFile(attachmentFile, request.getContextPath()));
            }
            announcementService.createAnnouncementForTeacher(obj, currentUser);

            if ("stream".equalsIgnoreCase(redirectTo) && obj.getClassroomId() != null) {
                return "redirect:/classroom/stream/" + obj.getClassroomId() + "?posted=true";
            }
            return "redirect:/announcement/list?" + (obj.getClassroomId() != null ? "classroomId=" + obj.getClassroomId() + "&" : "") + "posted=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", "Error creating announcement: " + e.getMessage());
            model.addAttribute("announcementObj", obj);
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            model.addAttribute("activeNav", "classes");
            return "announcement/create";
        }
    }

    @GetMapping({"", "/", "/list"})
    public String getAllAnnouncements(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "posted", required = false) String posted,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(posted)) {
            model.addAttribute("success", "Announcement posted successfully!");
        } else if ("true".equals(updated)) {
            model.addAttribute("success", "Announcement updated successfully!");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Announcement deleted.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        try {
            List<ClassroomDTO> userClassrooms = classroomService.getClassroomsForUser(currentUser);
            List<AnnouncementDTO> announcementList = announcementService.getAnnouncementsForUser(currentUser, classroomId);
            Map<Integer, List<CommentDTO>> commentsMap = announcementService.buildCommentsMap(announcementList);
            ClassroomDTO classroom = classroomId != null ? classroomService.getByClassroomId(classroomId) : null;

            model.addAttribute("classroom", classroom);
            model.addAttribute("announcementList", announcementList);
            model.addAttribute("commentsMap", commentsMap);
            model.addAttribute("classrooms", userClassrooms);
            model.addAttribute("selectedClassroomId", classroomId);
            model.addAttribute("user", currentUser);
            model.addAttribute("activeNav", "classes");
            return "announcement/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            return "redirect:/announcement/list";
        }
    }

    @GetMapping("/getbyid/{id}")
    public String getByAnnouncementId(@PathVariable("id") Integer id, HttpSession session, Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        AnnouncementDTO obj = announcementService.getByAnnouncementId(id);
        if (obj == null || !classroomService.isTeacherOwner(obj.getClassroomId(), currentUser.getId())) {
            return "redirect:/access-denied";
        }
        m.addAttribute("obj", obj);
        m.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        m.addAttribute("activeNav", "classes");
        return "announcement/edit";
    }

    @PostMapping("/update")
    public String updateAnnouncement(
            @Valid @ModelAttribute("obj") AnnouncementDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "attachmentFile", required = false) MultipartFile attachmentFile,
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
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            model.addAttribute("activeNav", "classes");
            return "announcement/edit";
        }

        try {
            if (attachmentFile != null && !attachmentFile.isEmpty()) {
                dto.setAttachmentUrl(FileStorageHelper.storeFile(attachmentFile, request.getContextPath()));
            }
            announcementService.updateAnnouncementForTeacher(dto, currentUser);
            return "redirect:/announcement/list?" + (dto.getClassroomId() != null ? "classroomId=" + dto.getClassroomId() + "&" : "") + "updated=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", "Error updating announcement: " + e.getMessage());
            model.addAttribute("obj", dto);
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            return "announcement/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteAnnouncement(
            @PathVariable("id") Integer id,
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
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
            Integer resolvedClassroomId = announcementService.deleteAnnouncementForTeacher(id, currentUser);
            Integer targetClassroomId = classroomId != null ? classroomId : resolvedClassroomId;
            if ("stream".equalsIgnoreCase(redirectTo) && targetClassroomId != null) {
                return "redirect:/classroom/stream/" + targetClassroomId + "?deleted=true";
            }
            return "redirect:/announcement/list?" + (targetClassroomId != null ? "classroomId=" + targetClassroomId + "&" : "") + "deleted=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }
}
