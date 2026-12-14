package com.spring.controller;

import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;
import com.spring.service.CommentService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/create")
    public String createComment(
            @ModelAttribute("commentObj") CommentDTO obj,
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        try {
            Integer resolvedClassroomId = commentService.addComment(obj.getAnnouncementId(), obj.getCommentText(), currentUser);
            Integer targetClassroomId = resolvedClassroomId != null ? resolvedClassroomId : classroomId;
            if ("stream".equalsIgnoreCase(redirectTo) && targetClassroomId != null) {
                return "redirect:/classroom/stream/" + targetClassroomId + "?commented=true";
            }
            if (targetClassroomId != null) {
                return "redirect:/announcement/list?classroomId=" + targetClassroomId;
            }
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
        return "redirect:/announcement/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteComment(
            @PathVariable("id") Integer id,
            @RequestParam(value = "classroomId", required = false) Integer classroomId,
            @RequestParam(value = "redirectTo", required = false) String redirectTo,
            HttpSession session) {

        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }

        try {
            Integer resolvedClassroomId = commentService.deleteCommentAuthorized(id, currentUser);
            Integer targetClassroomId = resolvedClassroomId != null ? resolvedClassroomId : classroomId;
            if ("stream".equalsIgnoreCase(redirectTo) && targetClassroomId != null) {
                return "redirect:/classroom/stream/" + targetClassroomId;
            }
            return "redirect:/announcement/list" + (targetClassroomId != null ? "?classroomId=" + targetClassroomId : "");
        } catch (IllegalStateException ex) {
            return "redirect:/access-denied";
        }
    }
}
