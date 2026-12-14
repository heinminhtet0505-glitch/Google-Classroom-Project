package com.spring.controller;

import java.util.List;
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
import com.spring.dto.ClassroomDTO;
import com.spring.dto.MaterialDTO;
import com.spring.dto.UserDTO;
import com.spring.service.ClassroomService;
import com.spring.service.MaterialService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/material")
public class MaterialController {

    private final MaterialService materialService;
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

        MaterialDTO dto = new MaterialDTO();
        if (classroomId != null) {
            dto.setClassroomId(classroomId);
        }

        ModelAndView mav = new ModelAndView("material/create", "materialObj", dto);
        mav.addObject("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        mav.addObject("selectedClassroomId", classroomId);
        mav.addObject("activeNav", "materials");
        return mav;
    }

    @PostMapping("/create")
    public String createMaterial(
            @Valid @ModelAttribute("materialObj") MaterialDTO obj,
            BindingResult bindingResult,
            @RequestParam(value = "materialFile", required = false) MultipartFile materialFile,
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
            populateCreateFormModel(obj, currentUser.getId(), model);
            return "material/create";
        }

        try {
            if (materialFile != null && !materialFile.isEmpty()) {
                obj.setFileUrl(FileStorageHelper.storeFile(materialFile, request.getContextPath()));
            }
            materialService.createMaterialForTeacher(obj, currentUser);
            return "redirect:/material/list?classroomId=" + (obj.getClassroomId() != null ? obj.getClassroomId() : "") + "&uploaded=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            populateCreateFormModel(obj, currentUser.getId(), model);
            return "material/create";
        }
    }

    @GetMapping({"", "/", "/list"})
    public String getAllMaterials(
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "uploaded", required = false) String uploaded,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        if ("true".equals(uploaded)) {
            model.addAttribute("success", "Learning material uploaded successfully!");
        } else if ("true".equals(updated)) {
            model.addAttribute("success", "Learning material updated successfully!");
        } else if ("true".equals(deleted)) {
            model.addAttribute("success", "Learning material deleted.");
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        try {
            List<ClassroomDTO> userClassrooms = classroomService.getClassroomsForUser(currentUser);
            List<MaterialDTO> materialList = materialService.getMaterialsForUser(currentUser, classroomId);
            ClassroomDTO classroom = classroomId != null ? classroomService.getByClassroomId(classroomId) : null;

            model.addAttribute("classroom", classroom);
            model.addAttribute("materialList", materialList);
            model.addAttribute("classrooms", userClassrooms);
            model.addAttribute("selectedClassroomId", classroomId);
            model.addAttribute("user", currentUser);
            model.addAttribute("activeNav", "materials");
            return "material/list";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            return "redirect:/material/list";
        }
    }

    @GetMapping("/getbyid/{id}")
    public String getByMaterialId(@PathVariable("id") Integer id, HttpSession session, Model m) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "TEACHER")) {
            return "redirect:/access-denied";
        }

        MaterialDTO obj = materialService.getByMaterialId(id);
        if (obj == null || !classroomService.isTeacherOwner(obj.getClassroomId(), currentUser.getId())) {
            return "redirect:/access-denied";
        }
        m.addAttribute("obj", obj);
        m.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
        m.addAttribute("activeNav", "materials");
        return "material/edit";
    }

    @PostMapping("/update")
    public String updateMaterial(
            @Valid @ModelAttribute("obj") MaterialDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "materialFile", required = false) MultipartFile materialFile,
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
            model.addAttribute("activeNav", "materials");
            return "material/edit";
        }

        try {
            if (materialFile != null && !materialFile.isEmpty()) {
                dto.setFileUrl(FileStorageHelper.storeFile(materialFile, request.getContextPath()));
            }
            materialService.updateMaterialForTeacher(dto, currentUser);
            return "redirect:/material/list?classroomId=" + (dto.getClassroomId() != null ? dto.getClassroomId() : "") + "&updated=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        } catch (Exception e) {
            model.addAttribute("error", "Error updating material: " + e.getMessage());
            model.addAttribute("obj", dto);
            model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(currentUser.getId()));
            return "material/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteMaterial(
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
            Integer resolvedClassroomId = materialService.deleteMaterialForTeacher(id, currentUser);
            Integer targetClassId = classroomId != null ? classroomId : resolvedClassroomId;
            if ("classwork".equalsIgnoreCase(redirectTo) && targetClassId != null) {
                return "redirect:/classroom/classwork/" + targetClassId + "?deleted=true";
            }
            return "redirect:/material/list?" + (classroomId != null ? "classroomId=" + classroomId + "&" : "") + "deleted=true";
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }

    private void populateCreateFormModel(MaterialDTO obj, Integer teacherId, Model model) {
        model.addAttribute("materialObj", obj);
        model.addAttribute("classrooms", classroomService.getClassroomsByTeacherId(teacherId));
        model.addAttribute("activeNav", "materials");
    }
}
